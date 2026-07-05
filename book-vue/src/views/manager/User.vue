<template>
  <div class="user-container">
    <el-card shadow="hover" class="search-card glass-card">
      <el-form :inline="true" :model="data.searchForm" class="search-form">
        <el-form-item label="账号">
          <el-input v-model="data.searchForm.username" placeholder="请输入账号" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="data.searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="0" />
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
          <span class="card-title">读者列表</span>
          <el-button type="primary" class="action-btn" @click="handleAdd">新增读者</el-button>
        </div>
      </template>
      <el-table :data="data.tableData" stripe style="width: 100%" class="user-table">
        <el-table-column prop="id" label="读者ID" width="80">
          <template #default="scope">
            <span class="user-id">{{ scope.row.id }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="username" label="账号" width="150" />
        <el-table-column prop="phone" label="电话" width="130" />
        <el-table-column prop="email" label="邮箱" width="180" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'" class="status-tag">
              {{ scope.row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createDate" label="创建时间" width="180" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" class="edit-btn" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="warning" size="small" class="reset-btn" @click="handleResetPassword(scope.row)">重置密码</el-button>
            <el-button type="danger" size="small" class="delete-btn" @click="handleDelete(scope.row.id)">删除</el-button>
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

    <el-dialog
      v-model="data.dialogVisible"
      :title="data.dialogTitle"
      width="500px"
      class="form-dialog"
      @close="resetForm"
    >
      <el-form :model="data.form" :rules="data.rules" ref="formRef" label-width="100px" class="form-content">
        <el-form-item label="账号" prop="username">
          <el-input v-model="data.form.username" placeholder="请输入账号" :disabled="!!data.form.id" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!data.form.id">
          <el-input v-model="data.form.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="data.form.phone" placeholder="请输入电话" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="data.form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="data.form.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="data.dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const formRef = ref()

const data = reactive({
  tableData: [],
  pageNum: 1,
  pageSize: 10,
  total: 0,
  searchForm: {
    username: '',
    status: ''
  },
  dialogVisible: false,
  dialogTitle: '新增读者',
  form: {
    id: null,
    username: '',
    password: '',
    phone: '',
    email: '',
    status: 1,
    createDate: ''
  },
  rules: {
    username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
    password: [
      { required: true, message: '请输入密码', trigger: 'blur' },
      { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
    ],
    phone: [
      { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
    ],
    email: [
      { pattern: /^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\.[a-zA-Z0-9_-]+)+$/, message: '请输入正确的邮箱', trigger: 'blur' }
    ]
  }
})

const loadData = async () => {
  try {
    const params = {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      ...data.searchForm
    }
    console.log('请求参数:', params)

    const res = await request.get('/user/page', { params })
    console.log('完整响应:', res)

    // 兼容不同的响应格式
    if (res.code === '200' || res.code === 200) {
      // 尝试多种数据结构
      let records = []
      let total = 0

      if (res.data) {
        if (res.data.records) {
          records = res.data.records
          total = res.data.total || 0
        } else if (Array.isArray(res.data)) {
          records = res.data
          total = res.data.length
        } else if (res.data.list) {
          records = res.data.list
          total = res.data.total || res.data.list.length
        }
      }

      data.tableData = records
      data.total = total

      console.log('表格数据:', records)
      console.log('总数:', total)

      if (records.length === 0) {
        ElMessage.warning('暂无数据')
      }
    } else {
      ElMessage.error(res.msg || '加载数据失败')
      console.error('错误信息:', res)
    }
  } catch (error) {
    console.error('请求失败:', error)
    ElMessage.error('加载数据失败：' + (error.message || '网络错误'))
  }
}

const resetSearch = () => {
  data.searchForm = {
    username: '',
    status: ''
  }
  data.pageNum = 1
  loadData()
}

const handleAdd = () => {
  data.dialogTitle = '新增读者'
  data.form = {
    id: null,
    username: '',
    password: '',
    phone: '',
    email: '',
    status: 1,
    createDate: ''
  }
  data.dialogVisible = true
}

const handleEdit = (row) => {
  data.dialogTitle = '编辑读者'
  data.form = {
    id: row.id,
    username: row.username,
    password: '',
    phone: row.phone || '',
    email: row.email || '',
    status: row.status !== undefined ? row.status : 1,
    createDate: row.createDate || row.create_date || ''
  }
  data.dialogVisible = true
}

const handleResetPassword = (row) => {
  ElMessageBox.confirm(`确定重置用户 ${row.username} 的密码为 123456 吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      const res = await request.put(`/user/resetPassword/${row.id}`)
      if (res.code === '200') {
        ElMessage.success('密码重置成功')
      } else {
        ElMessage.error(res.msg || '重置失败')
      }
    } catch (error) {
      ElMessage.error('重置失败')
    }
  }).catch(() => {})
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除该读者吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      const res = await request.delete(`/user/${id}`)
      if (res.code === '200') {
        ElMessage.success('删除成功')
        loadData()
      } else {
        ElMessage.error(res.msg || '删除失败')
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const handleSubmit = async () => {
  formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const method = data.form.id ? 'put' : 'post'
        const url = data.form.id ? `/user/${data.form.id}` : '/user'
        
        const submitData = { ...data.form }
        if (!data.form.id) {
          delete submitData.createDate
        }
        
        const res = await request[method](url, submitData)
        if (res.code === '200') {
          ElMessage.success(data.form.id ? '编辑成功' : '新增成功')
          data.dialogVisible = false
          loadData()
        } else {
          ElMessage.error(res.msg || '操作失败')
        }
      } catch (error) {
        ElMessage.error('操作失败')
      }
    }
  })
}

const resetForm = () => {
  formRef.value?.resetFields()
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.user-container {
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

.user-table {
  border-radius: 12px;
  overflow: hidden;
}

.user-table :deep(.el-table__row) {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.user-table :deep(.el-table__row:hover) {
  background: linear-gradient(90deg, rgba(76, 175, 80, 0.1) 0%, rgba(139, 195, 74, 0.05) 100%);
  transform: scale(1.002);
  box-shadow: inset 0 0 20px rgba(76, 175, 80, 0.1);
}

.user-table :deep(.el-table__row) td {
  transition: all 0.3s ease;
}

.user-table :deep(.el-table__row:hover) td {
  color: #2e7d32;
}

.user-table :deep(.el-table__header-wrapper) {
  background: linear-gradient(135deg, #4CAF50 0%, #8BC34A 100%) !important;
  border-radius: 12px 12px 0 0 !important;
}

.user-table :deep(.el-table__header) {
  background: linear-gradient(135deg, #4CAF50 0%, #8BC34A 100%) !important;
}

.user-table :deep(.el-table__header tr) {
  background: linear-gradient(135deg, #4CAF50 0%, #8BC34A 100%) !important;
}

.user-table :deep(.el-table__header th) {
  background: transparent !important;
  color: #ffffff !important;
  font-weight: 600 !important;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.2);
  border-bottom: 0 !important;
}

.user-table :deep(.el-table__header th>.cell) {
  color: #ffffff !important;
}

.user-table :deep(.el-table__header th.is-leaf) {
  background: transparent !important;
  color: #ffffff !important;
}

.user-table :deep(.el-table__body) {
  background: rgba(255, 255, 255, 0.95) !important;
}

.user-table :deep(.el-table) {
  --el-table-header-text-color: #ffffff;
  --el-table-header-bg-color: #4CAF50;
}

.user-id {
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

.user-id:hover {
  transform: scale(1.1);
  box-shadow: 0 5px 15px rgba(76, 175, 80, 0.6);
}

.status-tag {
  font-weight: 600;
  border-radius: 20px;
  padding: 4px 12px;
}

.status-tag :deep(.el-tag--success) {
  background: linear-gradient(135deg, #81C784 0%, #66BB6A 100%);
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

.edit-btn {
  background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
  border: none;
  border-radius: 6px;
  margin-right: 8px;
  box-shadow: 0 3px 10px rgba(76, 175, 80, 0.3);
  transition: all 0.3s ease;
}

.edit-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 5px 15px rgba(76, 175, 80, 0.4);
}

.delete-btn {
  background: linear-gradient(135deg, #EF5350 0%, #E53935 100%);
  border: none;
  border-radius: 6px;
  box-shadow: 0 3px 10px rgba(239, 83, 80, 0.3);
  transition: all 0.3s ease;
}

.delete-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 5px 15px rgba(239, 83, 80, 0.4);
}

.form-dialog :deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(76, 175, 80, 0.2);
}

.form-dialog :deep(.el-dialog__header) {
  background: linear-gradient(135deg, #4CAF50 0%, #8BC34A 100%);
}

.form-dialog :deep(.el-dialog__title) {
  color: rgb(255, 255, 255);
  font-weight: 600;
  font-size: 18px;
}

.form-dialog :deep(.el-dialog__close) {
  color: rgb(255, 255, 255);
}

.form-content :deep(.el-form-item__label) {
  color: #2e7d32;
  font-weight: 500;
}

.form-content :deep(.el-input__wrapper) {
  border-radius: 8px;
  transition: all 0.3s ease;
}

.form-content :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 10px rgba(76, 175, 80, 0.2);
}

.form-content :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 15px rgba(76, 175, 80, 0.3);
  border-color: #4CAF50;
}

.cancel-btn {
  background: rgba(76, 175, 80, 0.1);
  color: #4CAF50;
  border: 1px solid rgba(76, 175, 80, 0.3);
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.cancel-btn:hover {
  background: rgba(76, 175, 80, 0.2);
}

.submit-btn {
  background: linear-gradient(135deg, #4CAF50 0%, #8BC34A 100%);
  border: none;
  border-radius: 8px;
  font-weight: 600;
  box-shadow: 0 4px 15px rgba(76, 175, 80, 0.3);
  transition: all 0.3s ease;
}

.submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(76, 175, 80, 0.4);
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
  .user-container {
    padding: 16px;
  }

  .search-form {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>