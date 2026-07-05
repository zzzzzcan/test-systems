<template>
  <div class="category-container">
    <el-card shadow="hover" class="table-card glass-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">图书分类列表</span>
          <el-button type="primary" class="action-btn" @click="handleAdd">新增分类</el-button>
        </div>
      </template>
      <el-table :data="data.tableData" stripe style="width: 100%" class="category-table">
        <el-table-column prop="id" label="分类ID" width="80">
          <template #default="scope">
            <span class="category-id">{{ scope.row.id }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="categoryName" label="分类名称" min-width="150" />
<!--        <el-table-column prop="createTime" label="创建时间" width="180" />-->
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" class="edit-btn" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" size="small" class="delete-btn" @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      v-model="data.dialogVisible"
      :title="data.dialogTitle"
      width="500px"
      class="form-dialog"
      @close="resetForm"
    >
      <el-form :model="data.form" :rules="data.rules" ref="formRef" label-width="100px" class="form-content">
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="data.form.categoryName" placeholder="请输入分类名称" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button class="cancel-btn" @click="data.dialogVisible = false">取消</el-button>
        <el-button type="primary" class="submit-btn" @click="handleSubmit">确定</el-button>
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
  dialogVisible: false,
  dialogTitle: '新增分类',
  form: {
    id: null,
    categoryName: ''
  },
  rules: {
    categoryName: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
  }
})

const loadData = async () => {
  try {
    const res = await request.get('/category/list')
    if (res.code === '200') {
      data.tableData = res.data
    }
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const handleAdd = () => {
  data.dialogTitle = '新增分类'
  data.form = {
    id: null,
    categoryName: ''
  }
  data.dialogVisible = true
}

const handleEdit = (row) => {
  data.dialogTitle = '编辑分类'
  data.form = { ...row }
  data.dialogVisible = true
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除该分类吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      const res = await request.delete(`/category/${id}`)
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
        const url = data.form.id ? `/category/${data.form.id}` : '/category'
        const res = await request[method](url, data.form)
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
.category-container {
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
  min-height: 400px;
}

.category-table {
  border-radius: 12px;
  overflow: hidden;
}

.category-table :deep(.el-table__row) {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.category-table :deep(.el-table__row:hover) {
  background: linear-gradient(90deg, rgba(76, 175, 80, 0.1) 0%, rgba(139, 195, 74, 0.05) 100%);
  transform: scale(1.002);
  box-shadow: inset 0 0 20px rgba(76, 175, 80, 0.1);
}

.category-table :deep(.el-table__row) td {
  transition: all 0.3s ease;
}

.category-table :deep(.el-table__row:hover) td {
  color: #2e7d32;
}

.category-table :deep(.el-table__header-wrapper) {
  background: linear-gradient(135deg, #4CAF50 0%, #8BC34A 100%) !important;
  border-radius: 12px 12px 0 0 !important;
}

.category-table :deep(.el-table__header) {
  background: linear-gradient(135deg, #4CAF50 0%, #8BC34A 100%) !important;
}

.category-table :deep(.el-table__header tr) {
  background: linear-gradient(135deg, #4CAF50 0%, #8BC34A 100%) !important;
}

.category-table :deep(.el-table__header th) {
  background: transparent !important;
  color: #ffffff !important;
  font-weight: 600 !important;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.2);
  border-bottom: 0 !important;
}

.category-table :deep(.el-table__header th>.cell) {
  color: #ffffff !important;
}

.category-table :deep(.el-table__header th.is-leaf) {
  background: transparent !important;
  color: #ffffff !important;
}

.category-table :deep(.el-table) {
  --el-table-header-text-color: #ffffff;
  --el-table-header-bg-color: #4CAF50;
}

.category-id {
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

.category-id:hover {
  transform: scale(1.1);
  box-shadow: 0 5px 15px rgba(76, 175, 80, 0.6);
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

@media (max-width: 768px) {
  .category-container {
    padding: 16px;
  }
}
</style>
