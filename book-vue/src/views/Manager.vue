<template>
  <div class="manager-container">
    <div class="header">
      <div class="header-left">
        <div class="logo-section">
          <div class="logo-icon">📚</div>
          <div class="platform-name">图书管理系统</div>
        </div>
      </div>
      <div class="header-right">
        <div class="user-info">
          <el-avatar
              :size="36"
              :src="user.avatar||'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"
              class="user-avatar"
          />
          <span class="user-name">{{ user.username || user.username }}</span>
          <span class="user-role">{{ user.role === 'admin' ? '管理员' : '读者' }}</span>
        </div>
      </div>
    </div>

    <div class="main-content">
      <div class="sidebar">
        <el-menu
            router
            class="custom-menu"
            :default-active="$route.path"
            :default-openeds="['/home', '2']"
        >
          <el-menu-item index="/home" class="menu-item">
            <el-icon>
              <HomeFilled/>
            </el-icon>
            <span>系统首页</span>
          </el-menu-item>

          <el-sub-menu index="2" v-if="user.role === 'admin'" class="submenu">
            <template #title>
              <el-icon><Reading/></el-icon>
              <span>图书管理</span>
            </template>
            <el-menu-item index="/book" class="menu-item">
              <el-icon><Notebook/></el-icon>
              <span>图书信息</span>
            </el-menu-item>
            <el-menu-item index="/category" class="menu-item">
              <el-icon><FolderOpened/></el-icon>
              <span>图书分类</span>
            </el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="3" v-if="user.role === 'admin'" class="submenu">
            <template #title>
              <el-icon><UserFilled/></el-icon>
              <span>用户管理</span>
            </template>
            <el-menu-item index="/user" class="menu-item">
              <el-icon><Users/></el-icon>
              <span>读者管理</span>
            </el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="4" v-if="user.role === 'admin'" class="submenu">
            <template #title>
              <el-icon><List/></el-icon>
              <span>借阅管理</span>
            </template>
            <el-menu-item index="/borrow" class="menu-item">
              <el-icon><List/></el-icon>
              <span>借阅记录</span>
            </el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="5" v-if="user.role === 'admin'" class="submenu">
            <template #title>
              <el-icon><Bell/></el-icon>
              <span>系统公告</span>
            </template>
            <el-menu-item index="/notice" class="menu-item">
              <el-icon><ChatDotRound/></el-icon>
              <span>公告管理</span>
            </el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="6" v-if="user.role === 'reader'" class="submenu">
            <template #title>
              <el-icon><Search/></el-icon>
              <span>图书借阅</span>
            </template>
            <el-menu-item index="/readerBook" class="menu-item">
              <el-icon><Notebook/></el-icon>
              <span>图书查询</span>
            </el-menu-item>
            <el-menu-item index="/myBorrow" class="menu-item">
              <el-icon><List/></el-icon>
              <span>我的借阅</span>
            </el-menu-item>
          </el-sub-menu>

          <div class="logout-section">
            <el-menu-item @click="logout" class="logout-btn">
              <el-icon><SwitchButton/></el-icon>
              <span>退出系统</span>
            </el-menu-item>
          </div>

        </el-menu>
      </div>

      <div class="content-area">
        <router-view/>
      </div>
    </div>

  </div>
</template>

<script setup>
import {useRoute} from 'vue-router'
import {ElMessageBox} from "element-plus";
import router from "@/router";
import {
  HomeFilled,
  Reading,
  FolderOpened,
  UserFilled,
  User,
  List,
  Bell,
  ChatDotRound,
  Search,
  Notebook,
  SwitchButton
} from '@element-plus/icons-vue'

const $route = useRoute()
console.log($route.path)

const user = JSON.parse(localStorage.getItem('login-user') || '{}');

const logout = () => {
  ElMessageBox.confirm('确定退出吗?', '确认', {type: 'warning'}).then(res => {
    localStorage.removeItem('login-user');
    localStorage.clear();
    router.push('/login')
  }).catch(err => {
    console.error(err);
  })
}

</script>

<style scoped>
.manager-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e8f5e9 100%);
}

.header {
  height: 72px;
  background: linear-gradient(135deg, #4CAF50 0%, #8BC34A 50%, #00BCD4 100%);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 35px;
  box-shadow: 0 4px 20px rgba(76, 175, 80, 0.3);
  position: relative;
  z-index: 10;
}

.header-left {
  display: flex;
  align-items: center;
}

.logo-section {
  display: flex;
  align-items: center;
  gap: 15px;
}

.logo-icon {
  width: 48px;
  height: 48px;
  background: rgba(255, 255, 255, 0.25);
  backdrop-filter: blur(12px);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.15);
  border: 2px solid rgba(255, 255, 255, 0.4);
}

.platform-name {
  font-weight: 700;
  font-size: 24px;
  color: white;
  letter-spacing: 1.5px;
  text-shadow: 0 3px 6px rgba(0, 0, 0, 0.2);
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 10px 18px;
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(12px);
  border-radius: 30px;
  transition: all 0.3s ease;
  border: 2px solid rgba(255, 255, 255, 0.3);
}

.user-info:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.2);
}

.user-avatar {
  border: 3px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 3px 10px rgba(0, 0, 0, 0.2);
}

.user-name {
  color: white;
  font-weight: 500;
  font-size: 15px;
}

.user-role {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.8);
  padding: 2px 8px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 10px;
}

.main-content {
  display: flex;
  min-height: calc(100vh - 70px);
}

.sidebar {
  width: 240px;
  background: linear-gradient(180deg, #ffffff 0%, #f9fff9 100%);
  box-shadow: 3px 0 20px rgba(76, 175, 80, 0.1);
  overflow-y: auto;
  border-right: 2px solid rgba(76, 175, 80, 0.1);
}

.custom-menu {
  border: none;
  height: 100%;
}

.menu-item {
  margin: 10px 14px;
  border-radius: 12px;
  transition: all 0.3s ease;
  font-weight: 500;
}

.menu-item:hover {
  background: linear-gradient(135deg, rgba(76, 175, 80, 0.15) 0%, rgba(139, 195, 74, 0.15) 100%);
  color: #4CAF50;
  transform: translateX(5px);
}

.menu-item.is-active {
  background: linear-gradient(135deg, #4CAF50 0%, #8BC34A 100%);
  color: white;
  box-shadow: 0 6px 18px rgba(76, 175, 80, 0.4);
  transform: translateX(8px);
}

.submenu {
  margin: 8px 12px;
}

.logout-section {
  margin-top: auto;
  padding: 15px 12px;
}

.logout-btn {
  border-radius: 12px;
  color: #FF5722;
  transition: all 0.3s ease;
  font-weight: 600;
}

.logout-btn:hover {
  background: rgba(255, 87, 34, 0.15);
  color: #FF5722;
  transform: scale(1.05);
}

.content-area {
  flex: 1;
  padding: 20px;
  background: #f5f7fa;
  overflow-y: auto;
}

:deep(.el-menu) {
  background: transparent;
}

:deep(.el-sub-menu__title) {
  border-radius: 10px;
  transition: all 0.3s;
}

:deep(.el-sub-menu__title:hover) {
  background: rgba(76, 175, 80, 0.1);
  color: #4CAF50;
  transform: translateX(3px);
}

:deep(th) {
  color: #333;
}
</style>