<template>
  <div class="notice-container">
    <el-card shadow="hover" class="table-card glass-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">📢 公告列表</span>
          <el-button type="primary" class="add-btn" @click="handleAdd">发布公告</el-button>
        </div>
      </template>
      <el-table :data="data.tableData" stripe style="width: 100%" class="notice-table">
        <el-table-column prop="id" label="公告ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="content" label="内容" min-width="300" show-overflow-tooltip />
        <el-table-column prop="fileName" label="附件" width="150">
          <template #default="scope">
            <el-link v-if="scope.row.fileName" type="primary" @click="downloadNoticeFile(scope.row.id)">
              📎 {{ scope.row.fileName }}
            </el-link>
            <span v-else class="no-file">无</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发布时间" width="180" />
        <el-table-column label="操作" width="150" fixed="right">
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
      width="650px"
      class="notice-dialog"
      @close="resetForm"
    >
      <el-form :model="data.form" :rules="data.rules" ref="formRef" label-width="100px" class="notice-form">
        <el-form-item label="标题" prop="title">
          <el-input v-model="data.form.title" placeholder="请输入公告标题" class="form-input" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="data.form.content"
            type="textarea"
            :rows="6"
            placeholder="请输入公告内容..."
            class="form-textarea"
          />
        </el-form-item>
        <el-form-item label="附件">
          <div class="upload-area">
            <el-upload
              class="upload-demo"
              :action="'/api/notice/upload'"
              :auto-upload="false"
              :file-list="data.form.fileList"
              :on-change="handleFileChange"
              :on-remove="handleFileRemove"
              :limit="1"
              accept=".doc,.docx,.pdf,.txt,.xlsx,.xls,.zip,.rar,.jpg,.jpeg,.png,.gif"
              drag
            >
              <div class="upload-box">
                <el-icon name="Upload" :size="48" class="upload-icon"></el-icon>
                <p class="upload-text">点击或拖拽文件到此处上传</p>
                <p class="upload-hint">支持 doc/docx/pdf/txt/xlsx/xls/zip/rar/jpg/png 格式，不超过 50MB</p>
              </div>
            </el-upload>
          </div>
          <div v-if="data.form.fileName" class="uploaded-file">
            <div class="file-info">
              <span class="file-icon">📄</span>
              <span class="file-name">{{ data.form.fileName }}</span>
              <span class="file-size">{{ formatFileSize(data.form.fileSize) }}</span>
            </div>
            <div class="file-actions">
              <el-button type="text" class="download-file-btn" @click="downloadFile">下载</el-button>
              <el-button type="text" class="remove-file-btn" @click="removeFile">删除</el-button>
            </div>
          </div>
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
  pageNum: 1,
  pageSize: 10,
  total: 0,
  dialogVisible: false,
  dialogTitle: '发布公告',
  form: {
    id: null,
    title: '',
    content: '',
    fileName: '',
    filePath: '',
    fileSize: null,
    fileList: [],
    deleteFile: false,
    file: null
  },
  rules: {
    title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
    content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
  }
})

const loadData = async () => {
  try {
    const params = {
      pageNum: data.pageNum,
      pageSize: data.pageSize
    }
    const res = await request.get('/notice/page', { params })
    if (res.code === '200') {
      data.tableData = res.data.records
      data.total = res.data.total
    }
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const handleAdd = () => {
  data.dialogTitle = '发布公告'
  data.form = {
    id: null,
    title: '',
    content: '',
    fileName: '',
    filePath: '',
    fileSize: null,
    fileList: [],
    deleteFile: false,
    file: null
  }
  data.dialogVisible = true
}

const handleEdit = (row) => {
  data.dialogTitle = '编辑公告'
  data.form = {
    id: row.id,
    title: row.title,
    content: row.content,
    fileName: row.fileName || '',
    filePath: row.filePath || '',
    fileSize: row.fileSize || null,
    fileList: [],
    deleteFile: false,
    file: null
  }
  data.dialogVisible = true
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除该公告吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      const res = await request.delete(`/notice/${id}`)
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

const handleFileChange = (file, fileList) => {
  data.form.file = file.raw
  data.form.fileList = fileList
  data.form.fileName = file.name
  data.form.fileSize = file.size
}

const handleFileRemove = () => {
  data.form.file = null
  data.form.fileList = []
  data.form.fileName = ''
  data.form.fileSize = null
}

const removeFile = () => {
  data.form.fileName = ''
  data.form.filePath = ''
  data.form.fileSize = null
  data.form.file = null
  data.form.fileList = []
  data.form.deleteFile = true
}

const downloadFile = () => {
  if (data.form.id) {
    window.open(`/api/notice/download/${data.form.id}`)
  }
}

const downloadNoticeFile = (id) => {
  window.open(`/api/notice/download/${id}`)
}

const formatFileSize = (size) => {
  if (!size) return ''
  if (size < 1024) return size + ' B'
  if (size < 1024 * 1024) return (size / 1024).toFixed(1) + ' KB'
  return (size / (1024 * 1024)).toFixed(2) + ' MB'
}

const handleSubmit = async () => {
  formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const formData = new FormData()
        formData.append('title', data.form.title)
        formData.append('content', data.form.content)
        
        if (data.form.file) {
          formData.append('file', data.form.file)
        }
        
        if (data.form.deleteFile) {
          formData.append('deleteFile', 'true')
        }
        
        const method = data.form.id ? 'put' : 'post'
        const url = data.form.id ? `/notice/${data.form.id}` : '/notice'
        
        // 不手动设置 Content-Type，让浏览器自动处理
        const res = await request[method](url, formData)
        
        if (res.code === '200') {
          ElMessage.success(data.form.id ? '编辑成功' : '发布成功')
          data.dialogVisible = false
          loadData()
        } else {
          ElMessage.error(res.msg || '操作失败')
        }
      } catch (error) {
        console.error('上传失败:', error)
        ElMessage.error('文件上传失败，请重试')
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
.notice-container {
  padding: 24px;
  background: linear-gradient(135deg, #e8f5e9 0%, #f1f8e9 50%, #f5f5dc 100%);
  min-height: calc(100vh - 90px);
}

.glass-card {
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid rgba(139, 195, 74, 0.15);
  border-radius: 16px;
  transition: all 0.3s ease;
}

.glass-card:hover {
  box-shadow: 0 8px 30px rgba(139, 195, 74, 0.15);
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
  color: #558b2f;
  letter-spacing: 1px;
}

.add-btn {
  background: linear-gradient(135deg, #8BC34A 0%, #689F38 100%);
  border: none;
  border-radius: 8px;
  padding: 8px 24px;
  font-weight: 600;
  box-shadow: 0 4px 15px rgba(139, 195, 74, 0.35);
  transition: all 0.3s ease;
}

.add-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(139, 195, 74, 0.45);
}

.notice-table {
  border-radius: 12px;
  overflow: hidden;
}

.notice-table :deep(.el-table__header-wrapper) {
  background: linear-gradient(135deg, #4CAF50 0%, #8BC34A 100%) !important;
  border-radius: 12px 12px 0 0 !important;
}

.notice-table :deep(.el-table__header) {
  background: linear-gradient(135deg, #4CAF50 0%, #8BC34A 100%) !important;
}

.notice-table :deep(.el-table__header tr) {
  background: linear-gradient(135deg, #4CAF50 0%, #8BC34A 100%) !important;
}

.notice-table :deep(.el-table__header th) {
  background: transparent !important;
  color: #ffffff !important;
  font-weight: 600 !important;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.2);
  border-bottom: 0 !important;
}

.notice-table :deep(.el-table__header th>.cell) {
  color: #ffffff !important;
}

.notice-table :deep(.el-table__header th.is-leaf) {
  background: transparent !important;
  color: #ffffff !important;
}

.notice-table :deep(.el-table__body) {
  background: rgba(255, 255, 255, 0.95) !important;
}

.notice-table :deep(.el-table) {
  --el-table-header-text-color: #ffffff;
  --el-table-header-bg-color: #4CAF50;
}

.notice-table :deep(.el-table__row) {
  transition: all 0.3s ease;
}

.notice-table :deep(.el-table__row:hover) {
  background: linear-gradient(90deg, rgba(76, 175, 80, 0.1) 0%, rgba(139, 195, 74, 0.05) 100%);
}

.no-file {
  color: #a5d6a7;
  font-size: 12px;
}

.edit-btn {
  background: linear-gradient(135deg, #8BC34A 0%, #689F38 100%);
  border: none;
  border-radius: 6px;
  margin-right: 8px;
  box-shadow: 0 3px 10px rgba(139, 195, 74, 0.3);
  transition: all 0.3s ease;
}

.edit-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 5px 15px rgba(139, 195, 74, 0.4);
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

.notice-dialog :deep(.el-dialog) {
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(139, 195, 74, 0.25);
}

.notice-dialog :deep(.el-dialog__header) {
  background: linear-gradient(135deg, #8BC34A 0%, #689F38 100%);
  padding: 20px 24px;
}

.notice-dialog :deep(.el-dialog__title) {
  color: white;
  font-weight: 600;
  font-size: 18px;
  letter-spacing: 1px;
}

.notice-dialog :deep(.el-dialog__close) {
  color: white;
}

.notice-form :deep(.el-form-item__label) {
  color: #558b2f;
  font-weight: 500;
  font-size: 14px;
}

.form-input :deep(.el-input__wrapper) {
  border-radius: 10px;
  transition: all 0.3s ease;
  border: 1px solid rgba(139, 195, 74, 0.3);
}

.form-input :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 12px rgba(139, 195, 74, 0.25);
}

.form-input :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 18px rgba(139, 195, 74, 0.4);
  border-color: #8BC34A;
}

.form-textarea :deep(.el-textarea__inner) {
  border-radius: 10px;
  border: 1px solid rgba(139, 195, 74, 0.3);
  transition: all 0.3s ease;
}

.form-textarea :deep(.el-textarea__inner:hover) {
  box-shadow: 0 0 12px rgba(139, 195, 74, 0.2);
}

.form-textarea :deep(.el-textarea__inner:focus) {
  box-shadow: 0 0 18px rgba(139, 195, 74, 0.35);
  border-color: #8BC34A;
}

.upload-area {
  margin-bottom: 15px;
}

.upload-demo :deep(.el-upload) {
  border: 2px dashed #86efac;
  border-radius: 16px;
  background: linear-gradient(135deg, #f0fdf4 0%, #ecfdf5 100%);
  transition: all 0.3s ease;
  min-height: 180px;
}

.upload-demo :deep(.el-upload:hover) {
  border-color: #22c55e;
  background: linear-gradient(135deg, #dcfce7 0%, #bbf7d0 100%);
  box-shadow: 0 4px 20px rgba(34, 197, 94, 0.15);
}

.upload-demo :deep(.el-upload.is-dragover) {
  border-color: #22c55e;
  background: linear-gradient(135deg, #bbf7d0 0%, #86efac 100%);
  transform: scale(1.02);
  box-shadow: 0 8px 30px rgba(34, 197, 94, 0.3);
}

.upload-demo :deep(.el-upload-dragger) {
  border: none;
  background: transparent;
  width: 100%;
  height: 100%;
}

.upload-box {
  padding: 40px 30px;
  text-align: center;
}

.upload-icon {
  color: #22c55e;
  margin-bottom: 16px;
  transition: all 0.3s ease;
}

.upload-demo :deep(.el-upload:hover) .upload-icon,
.upload-demo :deep(.el-upload.is-dragover) .upload-icon {
  transform: scale(1.2);
}

.upload-text {
  color: #16a34a;
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 10px;
}

.upload-hint {
  color: #4ade80;
  font-size: 13px;
}

.uploaded-file {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: linear-gradient(135deg, rgba(139, 195, 74, 0.1) 0%, rgba(76, 175, 80, 0.08) 100%);
  border-radius: 10px;
  border: 1px solid rgba(139, 195, 74, 0.2);
}

.file-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.file-icon {
  font-size: 20px;
}

.file-name {
  color: #558b2f;
  font-weight: 500;
  max-width: 250px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.file-size {
  color: #a5d6a7;
  font-size: 12px;
}

.file-actions {
  display: flex;
  gap: 15px;
}

.download-file-btn {
  color: #8BC34A;
  font-weight: 500;
  font-size: 13px;
}

.download-file-btn:hover {
  color: #689F38;
}

.remove-file-btn {
  color: #EF5350;
  font-weight: 500;
  font-size: 13px;
}

.remove-file-btn:hover {
  color: #E53935;
}

.cancel-btn {
  background: rgba(139, 195, 74, 0.1);
  color: #8BC34A;
  border: 1px solid rgba(139, 195, 74, 0.3);
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.cancel-btn:hover {
  background: rgba(139, 195, 74, 0.2);
}

.submit-btn {
  background: linear-gradient(135deg, #8BC34A 0%, #689F38 100%);
  border: none;
  border-radius: 8px;
  font-weight: 600;
  box-shadow: 0 4px 15px rgba(139, 195, 74, 0.35);
  transition: all 0.3s ease;
}

.submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(139, 195, 74, 0.45);
}

.pagination {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
}

.pagination :deep(.el-pagination__btn.is-active) {
  background: linear-gradient(135deg, #8BC34A 0%, #689F38 100%);
  border-color: transparent;
}

@media (max-width: 768px) {
  .notice-container {
    padding: 16px;
  }

  .uploaded-file {
    flex-direction: column;
    gap: 10px;
    align-items: flex-start;
  }
}
</style>