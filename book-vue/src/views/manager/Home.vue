<template>
  <div class="manager-container">
    <!-- 欢迎卡片 -->
    <div class="welcome-card">
      <el-card class="welcome-card-inner">
        <template #header>
          <div class="welcome-header">
            <div class="welcome-avatar">
              <el-icon :size="32" color="#fff"><Sunny /></el-icon>
            </div>
            <div class="welcome-text">
              <h2>欢迎您，{{ user.username || '管理员' }}</h2>
              <p>{{ greetingText }}</p>
            </div>
          </div>
        </template>
      </el-card>
    </div>

    <!-- 统计数据卡片 -->
    <div class="stat-cards">
      <el-row :gutter="20">
        <el-col :span="6" v-for="(stat, index) in statistics" :key="stat.title">
          <el-card shadow="hover" :body-style="{ padding: '25px' }" class="stat-card" :class="'stat-card-' + index">
            <div class="stat-card-content">
              <div class="stat-icon-wrapper" :class="'stat-icon-' + index">
                <el-icon :size="28"><component :is="stat.icon" /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stat.value }}</div>
                <div class="stat-title">{{ stat.title }}</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 最近借阅和公告 -->
    <div class="row-cards">
      <el-card shadow="hover" class="glass-card recent-borrow">
        <template #header>
          <span class="card-title">最近借阅</span>
        </template>
        <el-table :data="data.recentBorrows" style="width: 100%" class="home-table">
          <el-table-column prop="bookName" label="书名" min-width="150" />
          <el-table-column prop="userName" label="借阅人" width="100"/>
          <el-table-column prop="borrowTime" label="借阅时间" width="180" />
        </el-table>
      </el-card>

      <el-card shadow="hover" class="glass-card recent-notice">
        <template #header>
          <span class="card-title">最新公告</span>
        </template>
        <el-table :data="data.recentNotices" style="width: 100%" class="home-table">
          <el-table-column prop="title" label="标题" min-width="200" />
          <el-table-column prop="createTime" label="发布时间" width="180" />
        </el-table>
      </el-card>
    </div>

    <!-- 走马灯图书展示 -->
    <div class="carousel-section">
      <el-card>
        <template #header>
          <div class="section-header">
            <h3>热门图书推荐</h3>
            <p>精选好书，尽在眼前</p>
          </div>
        </template>
        <el-carousel :interval="3000" type="card" height="380px">
          <el-carousel-item v-for="book in carouselBooks" :key="book.id">
            <div class="carousel-content">
              <el-image
                  :src="book.coverImage"
                  fit="contain"
                  class="carousel-image"
              >
                <template #error>
                  <div class="image-slot">
                    <el-icon><Picture /></el-icon>
                  </div>
                </template>
              </el-image>
              <div class="carousel-caption">
                <h3>{{ book.title }}</h3>
                <p class="author">{{ book.author }}</p>
                <p class="description">{{ book.description }}</p>
              </div>
            </div>
          </el-carousel-item>
        </el-carousel>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted, computed } from 'vue'
import { Sunny, Reading, User, Notebook, Bell, Picture } from '@element-plus/icons-vue'
import request from '@/utils/request'

const user = JSON.parse(localStorage.getItem('login-user') || '{}')

const greetingText = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return '夜深了，请注意休息！'
  if (hour < 9) return '早上好，开启活力的一天！'
  if (hour < 12) return '上午好，工作顺利！'
  if (hour < 14) return '中午好，请适当休息！'
  if (hour < 17) return '下午好，继续加油！'
  if (hour < 19) return '傍晚好，记得活动一下！'
  return '晚上好，不要太劳累！'
})

const data = reactive({
  recentBorrows: [],
  recentNotices: []
})

const statistics = ref([
  { title: '图书总数', value: 0, icon: 'Reading' },
  { title: '读者总数', value: 0, icon: 'User' },
  { title: '借阅中', value: 0, icon: 'Notebook' },
  { title: '公告数', value: 0, icon: 'Bell' }
])

const carouselBooks = ref([])

const loadStatistics = async () => {
  try {
    console.log('开始加载统计数据...')
    const res = await request.get('/book/stats')
    console.log('统计数据响应:', res)

    if (res.code === '200') {
      const numArr = res.data
      statistics.value = [
        { title: '图书总数', value: numArr[0] || 0, icon: 'Reading' },
        { title: '读者总数', value: numArr[1] || 0, icon: 'User' },
        { title: '借阅中', value: numArr[2] || 0, icon: 'Notebook' },
        { title: '公告数', value: numArr[3] || 0, icon: 'Bell' }
      ]
      console.log('统计数据:', statistics.value)
    } else {
      console.error('统计数据加载失败:', res.msg || res.message)
    }
  } catch (error) {
    console.error('加载统计数据异常:', error)
  }
}

const loadRecentBorrows = async () => {
  try {
    console.log('开始加载最近借阅...')
    const res = await request.get('/borrow/recent')
    console.log('最近借阅响应:', res)

    if (res.code === '200' || res.code === 200) {
      data.recentBorrows = res.data || []
      console.log('最近借阅数据:', data.recentBorrows)
    } else {
      console.error('最近借阅加载失败:', res.msg || res.message)
    }
  } catch (error) {
    console.error('加载最近借阅异常:', error)
  }
}

const loadRecentNotices = async () => {
  try {
    console.log('开始加载最新公告...')
    const res = await request.get('/notice/recent')
    console.log('最新公告响应:', res)

    if (res.code === '200' || res.code === 200) {
      data.recentNotices = res.data || []
      console.log('最新公告数据:', data.recentNotices)
    } else {
      console.error('最新公告加载失败:', res.msg || res.message)
    }
  } catch (error) {
    console.error('加载最新公告异常:', error)
  }
}

const loadCarouselBooks = async () => {
  try {
    console.log('开始加载轮播图书...')
    const res = await request.get('/book/hot')
    console.log('轮播图书响应:', res)

    if (res.code === '200' || res.code === 200) {
      carouselBooks.value = (res.data || []).slice(0, 6).map(book => ({
        id: book.id,
        coverImage: book.coverImage || 'https://via.placeholder.com/400x300?text=No+Cover',
        title: book.title,
        author: book.author,
        description: book.description || '暂无描述'
      }))
      console.log('轮播图书数据:', carouselBooks.value)
    } else {
      console.error('轮播图书加载失败:', res.msg || res.message)
    }
  } catch (error) {
    console.error('加载轮播图书异常:', error)
  }
}

onMounted(() => {
  loadStatistics()
  loadRecentBorrows()
  loadRecentNotices()
  loadCarouselBooks()
})
</script>

<style scoped>
.manager-container {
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

.data-card {
  background: rgba(255, 255, 255, 0.95);
  border: 1px solid rgba(76, 175, 80, 0.2);
  border-radius: 12px;
  transition: all 0.3s ease;
  overflow: hidden;
}

.data-card:hover {
  box-shadow: 0 4px 20px rgba(76, 175, 80, 0.15);
  transform: translateY(-2px);
}

.data-card :deep(.el-card__header) {
  background: linear-gradient(135deg, rgba(76, 175, 80, 0.05) 0%, rgba(139, 195, 74, 0.03) 100%);
  border-bottom: 1px solid rgba(76, 175, 80, 0.15);
  padding: 18px 24px;
}

.stats-card {
  margin-bottom: 24px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: linear-gradient(135deg, rgba(76, 175, 80, 0.05) 0%, rgba(139, 195, 74, 0.03) 100%);
  border-radius: 12px;
  transition: all 0.3s ease;
}

.stat-item:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(76, 175, 80, 0.15);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.stat-item:hover .stat-icon {
  transform: scale(1.1);
}

.book-icon {
  background: linear-gradient(135deg, #4CAF50 0%, #8BC34A 100%);
  color: white;
  box-shadow: 0 4px 15px rgba(76, 175, 80, 0.3);
}

.user-icon {
  background: linear-gradient(135deg, #2196F3 0%, #64B5F6 100%);
  color: white;
  box-shadow: 0 4px 15px rgba(33, 150, 243, 0.3);
}

.borrow-icon {
  background: linear-gradient(135deg, #FF9800 0%, #FFB74D 100%);
  color: white;
  box-shadow: 0 4px 15px rgba(255, 152, 0, 0.3);
}

.notice-icon {
  background: linear-gradient(135deg, #E91E63 0%, #F48FB1 100%);
  color: white;
  box-shadow: 0 4px 15px rgba(233, 30, 99, 0.3);
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #1b5e20;
}

.stat-label {
  font-size: 14px;
  color: #66bb6a;
  margin-top: 4px;
}

.row-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 24px;
  margin-bottom: 25px;
}

.card-title {
  font-size: 18px;
  font-weight: 700;
  color: #1b5e20;
  letter-spacing: 0.5px;
}

.home-table {
  border-radius: 12px;
  overflow: hidden;
  background: transparent;
}

.home-table :deep(.el-table__row) {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.home-table :deep(.el-table__row:hover) {
  background: linear-gradient(90deg, rgba(76, 175, 80, 0.08) 0%, rgba(139, 195, 74, 0.04) 100%);
  transform: scale(1.002);
}

.home-table :deep(.el-table__row) td {
  transition: all 0.3s ease;
}

.home-table :deep(.el-table__row:hover) td {
  color: #2e7d32;
}

.home-table :deep(.el-table__header-wrapper) {
  background: linear-gradient(135deg, #4CAF50 0%, #8BC34A 100%) !important;
  border-radius: 12px 12px 0 0 !important;
}

.home-table :deep(.el-table__header) {
  background: linear-gradient(135deg, #4CAF50 0%, #8BC34A 100%) !important;
}

.home-table :deep(.el-table__header tr) {
  background: linear-gradient(135deg, #4CAF50 0%, #8BC34A 100%) !important;
}

.home-table :deep(.el-table__header th) {
  background: transparent !important;
  color: #ffffff !important;
  font-weight: 600 !important;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.2);
  border-bottom: 0 !important;
}

.home-table :deep(.el-table__header th>.cell) {
  color: #ffffff !important;
}

.home-table :deep(.el-table__body) {
  background: rgba(255, 255, 255, 0.95) !important;
}

.home-table :deep(.el-table) {
  --el-table-header-text-color: #ffffff;
  --el-table-header-bg-color: #4CAF50;
}

.borrower-text {
  display: inline-block;
  font-weight: 600;
  color: #2e7d32;
  padding: 4px 10px;
  border-radius: 8px;
  background: linear-gradient(135deg, rgba(76, 175, 80, 0.1) 0%, rgba(139, 195, 74, 0.05) 100%);
  transition: all 0.3s ease;
}

.borrower-text:hover {
  background: linear-gradient(135deg, rgba(76, 175, 80, 0.15) 0%, rgba(139, 195, 74, 0.1) 100%);
  color: #1b5e20;
  transform: translateY(-1px);
}

.carousel-section {
  margin-bottom: 25px;
}

.carousel-section .el-card {
  border-radius: 12px;
  border: none;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid rgba(76, 175, 80, 0.15);
  overflow: hidden;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.section-header h3 {
  margin: 0;
  font-size: 18px;
  color: #1b5e20;
  font-weight: 600;
}

.section-header p {
  margin: 0;
  font-size: 14px;
  color: #66bb6a;
}

.carousel-content {
  position: relative;
  width: 100%;
  height: 100%;
  overflow: hidden;
  background: #f5f7fa;
}

.carousel-image {
  width: 100%;
  height: 100%;
  object-fit: contain;
  padding: 15px;
  transition: transform 0.5s ease;
}

.carousel-content:hover .carousel-image {
  transform: scale(1.03);
}

.carousel-caption {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: linear-gradient(to top,
    rgba(0, 0, 0, 0.8) 0%,
    rgba(0, 0, 0, 0.5) 50%,
    transparent 100%);
  backdrop-filter: blur(6px);
  -webkit-backdrop-filter: blur(6px);
  padding: 15px 18px 12px;
  border-radius: 0 0 8px 8px;
  box-shadow: 0 -2px 15px rgba(0, 0, 0, 0.2);
}

.carousel-caption::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(90deg,
    transparent 0%,
    rgba(255, 255, 255, 0.25) 50%,
    transparent 100%);
}

.carousel-caption h3 {
  margin: 0 0 6px;
  font-size: 15px;
  font-weight: 600;
  color: #ffffff;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.5);
  line-height: 1.3;
}

.carousel-caption .author {
  margin: 0 0 4px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.85);
  font-style: italic;
}

.carousel-caption .description {
  margin: 0;
  font-size: 11px;
  color: rgba(255, 255, 255, 0.75);
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  background: linear-gradient(135deg, #f5f7fa 0%, #e8f5e9 100%);
  color: #4CAF50;
}

.manager-container .el-carousel__item {
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.carousel-section .el-card__header {
  padding: 20px 25px;
  border-bottom: 1px solid rgba(76, 175, 80, 0.15);
}

@media (max-width: 768px) {
  .manager-container {
    padding: 16px;
  }

  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .row-cards {
    grid-template-columns: 1fr;
  }

  .stat-value {
    font-size: 22px;
  }

  .carousel-caption h3 {
    font-size: 14px;
  }

  .carousel-caption .author {
    font-size: 12px;
  }

  .carousel-caption .description {
    font-size: 11px;
  }
}
</style>