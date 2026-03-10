<template>
    <el-container class="layout-container">
      <!-- 侧边栏 -->
      <el-aside width="220px" class="aside-container">
        <div class="logo">在线日记本</div>
        <el-menu
          :default-active="activeMenu"
          router
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409EFF"
          unique-opened
        >
          <!-- 我的日记菜单 -->
          <el-menu-item index="/diary/list">
            <el-icon><Document /></el-icon>
            <span>我的日记</span>
          </el-menu-item>
          <!-- 分类管理菜单 -->
          <el-menu-item index="/category">
            <el-icon><Menu /></el-icon>
            <span>分类管理</span>
          </el-menu-item>
          <!-- 个人中心子菜单 -->
          <el-sub-menu index="user-center">
            <template #title>
              <el-icon><User /></el-icon>
              <span>个人中心</span>
            </template>
            <el-menu-item index="/user/info">个人信息</el-menu-item>
            <el-menu-item index="/user/pwd">修改密码</el-menu-item>
          </el-sub-menu>
        </el-menu>
      </el-aside>
  
      <!-- 右侧主内容容器 -->
      <el-container class="main-wrapper">
        <!-- 顶部头部栏 -->
        <el-header class="header-container">
          <div class="user-info">
            <el-avatar :size="32" :src="userStore.userInfo.userPic" fit="cover">
              {{ userStore.userInfo.nickname?.charAt(0) || userStore.userInfo.username?.charAt(0) }}
            </el-avatar>
            <span class="username">{{ userStore.userInfo.nickname || userStore.userInfo.username }}</span>
          </div>
          <el-button type="danger" text @click="handleLogout">退出登录</el-button>
        </el-header>
  
        <!-- 页面内容渲染区 -->
        <el-main class="main-container">
          <router-view v-slot="{ Component }">
            <transition name="fade" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </el-main>
      </el-container>
    </el-container>
  </template>
  
  <script setup>
  import { computed, onMounted } from 'vue'
  import { useRoute, useRouter } from 'vue-router'
  import { ElMessageBox, ElMessage } from 'element-plus'
  import { useUserStore } from '@/store/user'
  import { getUserInfoAPI } from '@/api/user'
  
  // 路由实例
  const route = useRoute()
  const router = useRouter()
  // 用户状态管理
  const userStore = useUserStore()
  
  // 高亮当前激活的菜单，和路由路径完全匹配
  const activeMenu = computed(() => route.path)
  
  // 页面加载时，获取最新的用户信息（匹配接口文档1.3接口）
  onMounted(async () => {
    // 有Token时，自动获取用户最新信息
    if (userStore.token) {
      try {
        const res = await getUserInfoAPI()
        userStore.setUserInfo(res.data)
      } catch (error) {
        // Token失效时，清空信息跳转登录
        userStore.clearUserInfo()
        router.replace('/login')
      }
    }
  })
  
  // 退出登录方法
  const handleLogout = () => {
    ElMessageBox.confirm('确定要退出登录吗？', '温馨提示', {
      confirmButtonText: '确定退出',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      // 清空用户登录信息
      userStore.clearUserInfo()
      ElMessage.success('退出登录成功')
      // 跳转登录页
      router.replace('/login')
    }).catch(() => {
      // 取消操作无处理
    })
  }
  </script>
  
  <style scoped>
  /* 整体布局容器 */
  .layout-container {
    height: 100vh;
    width: 100vw;
    overflow: hidden;
  }
  
  /* 侧边栏样式 */
  .aside-container {
    background-color: #304156;
    height: 100%;
    overflow: hidden;
  }
  
  /* 侧边栏logo */
  .logo {
    height: 60px;
    line-height: 60px;
    text-align: center;
    color: #fff;
    font-size: 18px;
    font-weight: 600;
    border-bottom: 1px solid #2d3a4b;
    white-space: nowrap;
    overflow: hidden;
  }
  
  /* 右侧主内容容器 */
  .main-wrapper {
    height: 100vh;
    display: flex;
    flex-direction: column;
  }
  
  /* 顶部头部栏 */
  .header-container {
    background-color: #fff;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 20px;
    border-bottom: 1px solid #e6e6e6;
    flex-shrink: 0;
    height: 60px;
  }
  
  /* 头部用户信息 */
  .user-info {
    display: flex;
    align-items: center;
    gap: 10px;
  }
  .username {
    color: #303133;
    font-size: 14px;
  }
  
  /* 页面主内容区 */
  .main-container {
    padding: 20px;
    overflow-y: auto;
    background-color: #f5f7fa;
    flex: 1;
  }
  
  /* 页面切换过渡动画 */
  .fade-enter-active,
  .fade-leave-active {
    transition: opacity 0.3s ease;
  }
  .fade-enter-from,
  .fade-leave-to {
    opacity: 0;
  }
  </style>