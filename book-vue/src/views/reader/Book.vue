<template>
  <div class="reader-book-container">
    <el-card shadow="hover" class="search-card">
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
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-row :gutter="20" class="book-list">
      <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="book in data.tableData" :key="book.id">
        <el-card shadow="hover" class="book-card">
          <div class="book-cover">
            <el-image
              v-if="book.cover"
              :src="book.cover"
              fit="cover"
              style="width: 100%; height: 200px"
            >
              <template #error>
                <div class="image-slot">
                  <el-icon :size="50"><Picture /></el-icon>
                </div>
              </template>
            </el-image>
            <div v-else class="image-slot">
              <el-icon :size="50"><Picture /></el-icon>
            </div>
            <el-tag v-if="book.stock > 0" type="success" class="stock-tag">库存: {{ book.stock }}</el-tag>
            <el-tag v-else type="danger" class="stock-tag">暂无库存</el-tag>
          </div>
          <div class="book-info">
            <h3 class="book-title">{{ book.bookName }}</h3>
            <p class="book-author">作者: {{ book.author }}</p>
            <p class="book-publisher">出版社: {{ book.publisher }}</p>
            <p class="book-category">分类: {{ book.categoryName }}</p>
            <p class="book-desc" v-if="book.desc">{{ book.desc }}</p>
            <el-button
              type="primary"
              :disabled="book.stock <= 0"
              @click="handleBorrow(book)"
              class="borrow-btn"
            >
              {{ book.stock > 0 ? '借阅' : '暂无库存' }}
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <div class="pagination">
      <el-pagination
        v-model:current-page="data.pageNum"
        v-model:page-size="data.pageSize"
        :page-sizes="[12, 24, 48]"
        :total="data.total"
        layout="total, sizes, prev, pager, next"
        @size-change="loadData"
        @current-change="loadData"
      />
    </div>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Picture } from '@element-plus/icons-vue'
import request from '@/utils/request'

const data = reactive({
  tableData: [],
  categories: [],
  pageNum: 1,
  pageSize: 12,
  total: 0,
  searchForm: {
    bookName: '',
    author: '',
    categoryId: null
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

const handleBorrow = (book) => {
  ElMessageBox.confirm(`确定借阅《${book.bookName}》吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      const userStr = localStorage.getItem('login-user')
      const user = userStr ? JSON.parse(userStr) : null
      if (!user || !user.id) {
        ElMessage.error('请先登录')
        return
      }
      const res = await request.post('/borrow', { userId: user.id, bookId: book.id })
      if (res.code === '200') {
        ElMessage.success('借阅成功')
        loadData()
      } else {
        ElMessage.error(res.msg || '借阅失败')
      }
    } catch (error) {
      ElMessage.error('借阅失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  loadData()
  loadCategories()
})
</script>

<style scoped>
.reader-book-container {
  padding: 20px;
}

.search-card {
  margin-bottom: 20px;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.book-list {
  margin-bottom: 20px;
}

.book-card {
  margin-bottom: 20px;
  height: 100%;
  transition: all 0.3s;
}

.book-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.book-cover {
  position: relative;
  margin-bottom: 15px;
}

.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 200px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e8eef5 100%);
  color: #cbd5e0;
}

.stock-tag {
  position: absolute;
  top: 10px;
  right: 10px;
}

.book-info {
  padding: 0 10px;
}

.book-title {
  margin: 0 0 10px 0;
  font-size: 16px;
  font-weight: 600;
  color: #2d3748;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.book-author,
.book-publisher,
.book-category {
  margin: 5px 0;
  font-size: 14px;
  color: #718096;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.book-desc {
  margin: 10px 0;
  font-size: 13px;
  color: #718096;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.5;
  height: 39px;
}

.borrow-btn {
  width: 100%;
  margin-top: 15px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>