<template>
  <div class="borrow-container">
    <el-card shadow="hover" class="search-card glass-card">
      <el-form :inline="true" :model="data.searchForm" class="search-form">
        <el-form-item label="借阅状态">
          <el-select v-model="data.searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="未归还" :value="1" />
            <el-option label="已归还" :value="2" />
            <el-option label="逾期" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="action-btn" @click="loadData">查询</el-button>
          <el-button class="reset-btn" @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="hover" class="table-card glass-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">借阅记录列表</span>
        </div>
      </template>
      <el-table :data="data.tableData" stripe style="width: 100%" class="borrow-table">
        <el-table-column prop="id" label="借阅ID" width="80"/>
        <el-table-column prop="userName" label="借阅人" width="120"/>
        <el-table-column prop="phone" label="联系电话" width="130" />
        <el-table-column prop="bookName" label="图书名称" min-width="150" />
        <el-table-column prop="borrowTime" label="借出时间" width="180" />
        <el-table-column prop="expireTime" label="应还时间" width="180" />
        <el-table-column prop="returnTime" label="归还时间" width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)" class="status-tag">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button
              v-if="scope.row.status === 1"
              type="success"
              size="small"
              class="return-btn"
              @click="handleReturn(scope.row)"
            >
              归还
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination
          v-model:current-page="data.pageNum"
          v-model:page-size="data.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="data.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const data = reactive({
  tableData: [],
  pageNum: 1,
  pageSize: 10,
  total: 0,
  searchForm: {
    status: ''
  }
})

const getStatusType = (status) => {
  const typeMap = {
    1: 'warning',
    2: 'success',
    3: 'danger'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = {
    1: '未归还',
    2: '已归还',
    3: '逾期'
  }
  return textMap[status] || '未知'
}

const loadData = async () => {
  try {
    const params = {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      ...data.searchForm
    }
    const res = await request.get('/borrow/page', { params })
    if (res.code === '200') {
      data.tableData = res.data.records
      data.total = res.data.total
    }
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const resetSearch = () => {
  data.searchForm = {
    status: ''
  }
  data.pageNum = 1
  loadData()
}

const handleReturn = (row) => {
  ElMessageBox.confirm(`确定归还《${row.bookName}》吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      const res = await request.put(`/borrow/return/${row.id}`)
      if (res.code === '200') {
        ElMessage.success('归还成功')
        loadData()
      } else {
        ElMessage.error(res.msg || '归还失败')
      }
    } catch (error) {
      ElMessage.error('归还失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.borrow-container {
  padding: 24px;
  background: linear-gradient(135deg, #e8f5e9 0%, #f5f7fa 100%);
  min-height: calc(100vh - 90px);
}

.glass-card {
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid rgba(76, 175, 80, 0.15);
  border-radius: 16px;
  transition: all 0.3s ease;
}

.glass-card:hover {
  box-shadow: 0 8px 30px rgba(76, 175, 80, 0.15);
}

.search-card {
  margin-bottom: 24px;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  align-items: center;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: 18px;
  font-weight: 700;
  color: #1b5e20;
  letter-spacing: 1px;
}

.table-card {
  min-height: 500px;
}

.borrow-table {
  border-radius: 12px;
  overflow: hidden;
}

.borrow-table :deep(.el-table__row) {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.borrow-table :deep(.el-table__row:hover) {
  background: linear-gradient(90deg, rgba(76, 175, 80, 0.1) 0%, rgba(139, 195, 74, 0.05) 100%);
  transform: scale(1.002);
  box-shadow: inset 0 0 20px rgba(76, 175, 80, 0.1);
}

.borrow-table :deep(.el-table__row) td {
  transition: all 0.3s ease;
}

.borrow-table :deep(.el-table__row:hover) td {
  color: #2e7d32;
}

.borrow-table :deep(.el-table__header-wrapper) {
  background: linear-gradient(135deg, #4CAF50 0%, #8BC34A 100%) !important;
  border-radius: 12px 12px 0 0 !important;
}

.borrow-table :deep(.el-table__header) {
  background: linear-gradient(135deg, #4CAF50 0%, #8BC34A 100%) !important;
}

.borrow-table :deep(.el-table__header tr) {
  background: linear-gradient(135deg, #4CAF50 0%, #8BC34A 100%) !important;
}

.borrow-table :deep(.el-table__header th) {
  background: transparent !important;
  color: #ffffff !important;
  font-weight: 600 !important;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.2);
  border-bottom: 0 !important;
}

.borrow-table :deep(.el-table__header th>.cell) {
  color: #ffffff !important;
}

.borrow-table :deep(.el-table__header th.is-leaf) {
  background: transparent !important;
  color: #ffffff !important;
}

.borrow-table :deep(.el-table) {
  --el-table-header-text-color: #ffffff;
  --el-table-header-bg-color: #4CAF50;
}

.borrow-id {
  display: inline-block;
  background: linear-gradient(135deg, #4CAF50 0%, #8BC34A 100%);
  color: white;
  font-weight: 700;
  font-size: 14px;
  padding: 4px 12px;
  border-radius: 20px;
  box-shadow: 0 3px 10px rgba(76, 175, 80, 0.4);
  transition: all 0.3s ease;
}

.borrow-id:hover {
  transform: scale(1.1);
  box-shadow: 0 5px 15px rgba(76, 175, 80, 0.6);
}

.borrower-name {
  display: inline-block;
  font-weight: 600;
  color: #2e7d32;
  padding: 4px 10px;
  border-radius: 8px;
  background: linear-gradient(135deg, rgba(76, 175, 80, 0.1) 0%, rgba(139, 195, 74, 0.05) 100%);
  transition: all 0.3s ease;
}

.borrower-name:hover {
  background: linear-gradient(135deg, rgba(76, 175, 80, 0.15) 0%, rgba(139, 195, 74, 0.1) 100%);
  color: #1b5e20;
  transform: translateY(-1px);
}

.status-tag {
  font-weight: 600;
  border-radius: 20px;
  padding: 4px 12px;
}

.status-tag :deep(.el-tag--success) {
  background: linear-gradient(135deg, #81C784 0%, #66BB6A 100%);
}

.status-tag :deep(.el-tag--warning) {
  background: linear-gradient(135deg, #FFB74D 0%, #FFA726 100%);
}

.status-tag :deep(.el-tag--danger) {
  background: linear-gradient(135deg, #EF5350 0%, #E53935 100%);
}

.action-btn {
  background: linear-gradient(135deg, #4CAF50 0%, #8BC34A 100%);
  border: none;
  border-radius: 8px;
  padding: 8px 20px;
  font-weight: 600;
  box-shadow: 0 4px 15px rgba(76, 175, 80, 0.3);
  transition: all 0.3s ease;
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(76, 175, 80, 0.4);
  background: linear-gradient(135deg, #66BB6A 0%, #8BC34A 100%);
}

.reset-btn {
  background: rgba(76, 175, 80, 0.1);
  color: #4CAF50;
  border: 1px solid rgba(76, 175, 80, 0.3);
  border-radius: 8px;
  padding: 8px 20px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.reset-btn:hover {
  background: rgba(76, 175, 80, 0.2);
  border-color: rgba(76, 175, 80, 0.5);
}

.return-btn {
  background: linear-gradient(135deg, #81C784 0%, #66BB6A 100%);
  border: none;
  border-radius: 6px;
  box-shadow: 0 3px 10px rgba(129, 199, 132, 0.3);
  transition: all 0.3s ease;
}

.return-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 5px 15px rgba(129, 199, 132, 0.4);
}

.pagination {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
}

.pagination :deep(.el-pagination) {
  --el-pagination-button-color: #4CAF50;
}

.pagination :deep(.el-pagination__btn.is-active) {
  background: linear-gradient(135deg, #4CAF50 0%, #8BC34A 100%);
  border-color: transparent;
}

@media (max-width: 768px) {
  .borrow-container {
    padding: 16px;
  }

  .search-form {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>