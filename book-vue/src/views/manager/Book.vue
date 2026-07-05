<template>
  <div class="book-container">
    <el-card shadow="hover" class="search-card glass-card">
      <el-form :inline="true" :model="data.searchForm" class="search-form">
        <el-form-item label="书名">
          <el-input v-model="data.searchForm.bookName" placeholder="请输入书名" clearable />
        </el-form-item>
        <el-form-item label="作者">
          <el-input v-model="data.searchForm.author" placeholder="请输入作者" clearable />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="data.searchForm.categoryId" placeholder="请选择分类" clearable>
            <el-option
              v-for="item in data.categories"
              :key="item.id"
              :label="item.categoryName"
              :value="item.id"
            />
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
          <span class="card-title">图书列表</span>
          <el-button type="primary" class="action-btn" @click="handleAdd">新增图书</el-button>
        </div>
      </template>
      <el-table :data="data.tableData" stripe style="width: 100%" class="book-table">
        <el-table-column prop="id" label="图书ID" width="80">
          <template #default="scope">
            <span class="book-id">{{ scope.row.id }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="bookName" label="书名" min-width="150" />
        <el-table-column prop="author" label="作者" width="120" />
        <el-table-column prop="publisher" label="出版社" width="150" />
        <el-table-column prop="publishDate" label="出版日期" width="120" />
        <el-table-column prop="categoryName" label="分类" width="100">
          <template #default="scope">
            <el-tag type="success" class="category-tag">{{ scope.row.categoryName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.stock > 0 ? 'success' : 'danger'" class="stock-tag">
              {{ scope.row.stock }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="封面" width="100">
          <template #default="scope">
            <el-image
              v-if="scope.row.cover"
              :src="scope.row.cover"
              :preview-src-list="[scope.row.cover]"
              fit="cover"
              class="cover-image"
            />
            <span v-else class="no-cover">暂无封面</span>
          </template>
        </el-table-column>
        <el-table-column prop="desc" label="简介" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" class="edit-btn" @click="handleEdit(scope.row)">编辑</el-button>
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
      width="600px"
      class="form-dialog"
      @close="resetForm"
    >
      <el-form :model="data.form" :rules="data.rules" ref="formRef" label-width="100px" class="form-content">
        <el-form-item label="书名" prop="bookName">
          <el-input v-model="data.form.bookName" placeholder="请输入书名" />
        </el-form-item>
        <el-form-item label="作者" prop="author">
          <el-input v-model="data.form.author" placeholder="请输入作者" />
        </el-form-item>
        <el-form-item label="出版社" prop="publisher">
          <el-input v-model="data.form.publisher" placeholder="请输入出版社" />
        </el-form-item>
        <el-form-item label="出版日期" prop="publishDate">
          <el-date-picker
            v-model="data.form.publishDate"
            type="date"
            placeholder="请选择出版日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="data.form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option
              v-for="item in data.categories"
              :key="item.id"
              :label="item.categoryName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="data.form.stock" :min="0" :max="9999" />
        </el-form-item>
        <el-form-item label="封面" prop="cover">
          <el-input v-model="data.form.cover" placeholder="请输入封面URL" />
        </el-form-item>
        <el-form-item label="简介" prop="desc">
          <el-input
            v-model="data.form.desc"
            type="textarea"
            :rows="4"
            placeholder="请输入简介"
          />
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
  categories: [],
  pageNum: 1,
  pageSize: 10,
  total: 0,
  searchForm: {
    bookName: '',
    author: '',
    categoryId: null
  },
  dialogVisible: false,
  dialogTitle: '新增图书',
  form: {
    id: null,
    bookName: '',
    author: '',
    publisher: '',
    publishDate: '',
    categoryId: null,
    stock: 0,
    cover: '',
    desc: ''
  },
  rules: {
    bookName: [{ required: true, message: '请输入书名', trigger: 'blur' }],
    author: [{ required: true, message: '请输入作者', trigger: 'blur' }],
    publisher: [{ required: true, message: '请输入出版社', trigger: 'blur' }],
    publishDate: [{ required: true, message: '请选择出版日期', trigger: 'change' }],
    categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
    stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
  }
})

const loadData = async () => {
  try {
    const params = {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      ...data.searchForm
    }
    const res = await request.get('/book/page', { params })
    if (res.code === '200') {
      data.tableData = res.data.records
      data.total = res.data.total
    }
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const loadCategories = async () => {
  try {
    const res = await request.get('/category/list')
    if (res.code === '200') {
      data.categories = res.data
    }
  } catch (error) {
    ElMessage.error('加载分类失败')
  }
}

const resetSearch = () => {
  data.searchForm = {
    bookName: '',
    author: '',
    categoryId: null
  }
  data.pageNum = 1
  loadData()
}

const handleAdd = () => {
  data.dialogTitle = '新增图书'
  data.form = {
    id: null,
    bookName: '',
    author: '',
    publisher: '',
    publishDate: '',
    categoryId: null,
    stock: 0,
    cover: '',
    desc: ''
  }
  data.dialogVisible = true
}

const handleEdit = (row) => {
  data.dialogTitle = '编辑图书'
  data.form = { ...row }
  data.dialogVisible = true
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除该图书吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      const res = await request.delete(`/book/${id}`)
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
        const url = data.form.id ? `/book/${data.form.id}` : '/book'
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
  loadCategories()
})
</script>

<style scoped>
.book-container {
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

.book-table {
  border-radius: 12px;
  overflow: hidden;
}

.book-table :deep(.el-table__row) {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.book-table :deep(.el-table__row:hover) {
  background: linear-gradient(90deg, rgba(76, 175, 80, 0.1) 0%, rgba(139, 195, 74, 0.05) 100%);
  transform: scale(1.002);
  box-shadow: inset 0 0 20px rgba(76, 175, 80, 0.1);
}

.book-table :deep(.el-table__row) td {
  transition: all 0.3s ease;
}

.book-table :deep(.el-table__row:hover) td {
  color: #2e7d32;
}

.book-table :deep(.el-table__header-wrapper) {
  background: linear-gradient(135deg, #4CAF50 0%, #8BC34A 100%) !important;
  border-radius: 12px 12px 0 0 !important;
}

.book-table :deep(.el-table__header) {
  background: linear-gradient(135deg, #4CAF50 0%, #8BC34A 100%) !important;
}

.book-table :deep(.el-table__header tr) {
  background: linear-gradient(135deg, #4CAF50 0%, #8BC34A 100%) !important;
}

.book-table :deep(.el-table__header th) {
  background: transparent !important;
  color: #ffffff !important;
  font-weight: 600 !important;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.2);
  border-bottom: 0 !important;
}

.book-table :deep(.el-table__header th>.cell) {
  color: #ffffff !important;
}

.book-table :deep(.el-table__header th.is-leaf) {
  background: transparent !important;
  color: #ffffff !important;
}

.book-table :deep(.el-table__body) {
  background: rgba(255, 255, 255, 0.95) !important;
}

.book-table :deep(.el-table__row--striped) {
  background: rgba(76, 175, 80, 0.05) !important;
}

.book-table :deep(.el-table) {
  --el-table-header-text-color: #ffffff;
  --el-table-header-bg-color: #4CAF50;
}

.category-tag {
  background: linear-gradient(135deg, #C8E6C9 0%, #A5D6A7 100%);
  color: #2e7d32;
  border: none;
  font-weight: 500;
}

.stock-tag {
  font-weight: 600;
  border-radius: 20px;
  padding: 4px 12px;
}

.stock-tag :deep(.el-tag--success) {
  background: linear-gradient(135deg, #81C784 0%, #66BB6A 100%);
}

.stock-tag :deep(.el-tag--danger) {
  background: linear-gradient(135deg, #EF5350 0%, #E53935 100%);
}

.book-id {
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

.book-id:hover {
  transform: scale(1.1);
  box-shadow: 0 5px 15px rgba(76, 175, 80, 0.6);
}

.cover-image {
  width: 60px;
  height: 80px;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.cover-image:hover {
  transform: scale(1.1);
  box-shadow: 0 8px 20px rgba(76, 175, 80, 0.3);
}

.no-cover {
  color: #a5d6a7;
  font-size: 12px;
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
  .book-container {
    padding: 16px;
  }

  .search-form {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>