<template>
  <div class="my-borrow-container">
    <div class="stats-section">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="6" v-for="(stat, index) in statistics" :key="stat.title">
          <el-card shadow="hover" class="stat-card glass-card">
            <div class="stat-content">
              <div class="stat-icon" :class="stat.icon">
                <el-icon :size="28" :name="stat.icon"></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value"><span class="counter" :data-target="stat.value">{{ animatedValues[index] }}</span></div>
                <div class="stat-title">{{ stat.title }}</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <el-card shadow="hover" class="table-card glass-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">我的借阅记录</span>
        </div>
      </template>
      <el-table :data="data.tableData" stripe style="width: 100%" :empty-text="'暂无借阅记录'" class="borrow-table">
        <el-table-column prop="id" label="借阅ID" width="80" />
        <el-table-column prop="bookName" label="图书名称" min-width="150" />
        <el-table-column prop="author" label="作者" width="120" />
        <el-table-column prop="borrowTime" label="借出时间" width="180" />
        <el-table-column prop="expireTime" label="应还时间" width="180" />
        <el-table-column prop="returnTime" label="归还时间" width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :class="getStatusClass(scope.row.status)" class="status-tag">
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
import { reactive, ref, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const data = reactive({
  tableData: [],
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const statistics = ref([
  { title: '总借阅', value: 0, icon: 'BookOpen' },
  { title: '未归还', value: 0, icon: 'Clock' },
  { title: '已归还', value: 0, icon: 'CheckCircle' },
  { title: '逾期', value: 0, icon: 'AlertTriangle' }
])

const animatedValues = ref([0, 0, 0, 0])

// 获取当前登录用户信息
const user = JSON.parse(localStorage.getItem('login-user') || '{}');

const getStatusClass = (status) => {
  const classMap = {
    1: 'status-pending',
    2: 'status-returned',
    3: 'status-overdue'
  }
  return classMap[status] || 'status-default'
}

const getStatusText = (status) => {
  const textMap = {
    1: '未归还',
    2: '已归还',
    3: '逾期'
  }
  return textMap[status] || '未知'
}

const animateValue = (index, target, duration = 1500) => {
  const start = 0
  const startTime = performance.now()
  
  const animate = (currentTime) => {
    const elapsed = currentTime - startTime
    const progress = Math.min(elapsed / duration, 1)
    const easeOut = 1 - Math.pow(1 - progress, 3)
    
    animatedValues.value[index] = Math.floor(start + (target - start) * easeOut)
    
    if (progress < 1) {
      requestAnimationFrame(animate)
    }
  }
  
  requestAnimationFrame(animate)
}

const loadStatistics = async () => {
  try {
    // 方案1：获取足够多的记录来统计（推荐）
    const params = {
      pageNum: 1,
      pageSize: 1000,  // 获取足够多的记录
      userId: user.id || user.userId
    }
    
    const res = await request.get('/borrow/my', { params })
    if (res.code === '200') {
      const total = res.data.total
      const records = res.data.records
      
      let pending = 0
      let returned = 0
      let overdue = 0
      
      records.forEach(item => {
        if (item.status === 1) pending++
        else if (item.status === 2) returned++
        else if (item.status === 3) overdue++
      })
      
      statistics.value = [
        { title: '总借阅', value: total, icon: 'BookOpen' },
        { title: '未归还', value: pending, icon: 'Clock' },
        { title: '已归还', value: returned, icon: 'CheckCircle' },
        { title: '逾期', value: overdue, icon: 'AlertTriangle' }
      ]

      console.log('统计数据:', {
        total,
        pending,
        returned,
        overdue,
        recordsCount: records.length
      })
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
    ElMessage.error('加载统计数据失败')
    statistics.value = [
      { title: '总借阅', value: 0, icon: 'BookOpen' },
      { title: '未归还', value: 0, icon: 'Clock' },
      { title: '已归还', value: 0, icon: 'CheckCircle' },
      { title: '逾期', value: 0, icon: 'AlertTriangle' }
    ]
  }
}

watch(statistics, (newStats) => {
  newStats.forEach((stat, index) => {
    setTimeout(() => {
      animateValue(index, stat.value)
    }, index * 150)
  })
}, { deep: true })

const loadData = async () => {
  try {
    const params = {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      userId: user.id || user.userId
    }
    const res = await request.get('/borrow/my', { params })
    if (res.code === '200') {
      data.tableData = res.data.records
      data.total = res.data.total
    }
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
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
        loadStatistics()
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
  loadStatistics()
})
</script>

<style scoped>
.my-borrow-container {
  padding: 24px;
  background: linear-gradient(135deg, #e0f7fa 0%, #e8f5e9 50%, #f0fff4 100%);
  min-height: calc(100vh - 90px);
}

.glass-card {
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid rgba(0, 188, 212, 0.15);
  border-radius: 16px;
  transition: all 0.3s ease;
}

.glass-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 40px rgba(0, 188, 212, 0.2);
}

.stats-section {
  margin-bottom: 24px;
}

.stat-card {
  animation: fadeInUp 0.6s ease-out;
  animation-fill-mode: both;
}

.stat-card:nth-child(1) { animation-delay: 0.1s; }
.stat-card:nth-child(2) { animation-delay: 0.2s; }
.stat-card:nth-child(3) { animation-delay: 0.3s; }
.stat-card:nth-child(4) { animation-delay: 0.4s; }

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  box-shadow: 0 8px 20px rgba(0, 188, 212, 0.3);
  transition: all 0.3s ease;
}

.stat-icon.BookOpen {
  background: linear-gradient(135deg, #00BCD4 0%, #26C6DA 100%);
}

.stat-icon.Clock {
  background: linear-gradient(135deg, #FFC107 0%, #FFEB3B 100%);
  color: #333;
}

.stat-icon.CheckCircle {
  background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
}

.stat-icon.AlertTriangle {
  background: linear-gradient(135deg, #FF5722 0%, #FF7043 100%);
}

.stat-icon:hover {
  transform: scale(1.1);
}

.stat-info {
  flex-grow: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 800;
  color: #00838f;
  margin-bottom: 6px;
  font-family: 'SF Mono', 'Monaco', monospace;
}

.counter {
  display: inline-block;
  min-width: 2ch;
}

.stat-title {
  color: #26a69a;
  font-size: 14px;
  font-weight: 600;
}

.table-card {
  min-height: 500px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: 18px;
  font-weight: 700;
  color: #00838f;
  letter-spacing: 1px;
}

.borrow-table {
  border-radius: 12px;
  overflow: hidden;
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

.borrow-table :deep(.el-table__body) {
  background: rgba(255, 255, 255, 0.95) !important;
}

.borrow-table :deep(.el-table) {
  --el-table-header-text-color: #ffffff;
  --el-table-header-bg-color: #4CAF50;
}

.borrow-table :deep(.el-table__row) {
  transition: all 0.3s ease;
}

.borrow-table :deep(.el-table__row:hover) {
  background: linear-gradient(90deg, rgba(76, 175, 80, 0.1) 0%, rgba(139, 195, 74, 0.05) 100%);
}

.status-tag {
  border-radius: 20px;
  padding: 4px 14px;
  font-weight: 600;
  font-size: 12px;
  border: none;
}

.status-pending {
  background: linear-gradient(135deg, #FFC107 0%, #FFEB3B 100%);
  color: #e65100;
}

.status-returned {
  background: linear-gradient(135deg, #C8E6C9 0%, #A5D6A7 100%);
  color: #2e7d32;
}

.status-overdue {
  background: linear-gradient(135deg, #FFCDD2 0%, #EF9A9A 100%);
  color: #c62828;
}

.status-default {
  background: #e0e0e0;
  color: #616161;
}

.return-btn {
  background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
  border: none;
  border-radius: 6px;
  box-shadow: 0 3px 12px rgba(76, 175, 80, 0.3);
  transition: all 0.3s ease;
}

.return-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 18px rgba(76, 175, 80, 0.4);
}

.pagination {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
}

.pagination :deep(.el-pagination__btn.is-active) {
  background: linear-gradient(135deg, #00BCD4 0%, #26C6DA 100%);
  border-color: transparent;
}

@media (max-width: 768px) {
  .my-borrow-container {
    padding: 16px;
  }

  .stat-value {
    font-size: 24px;
  }
}
</style>