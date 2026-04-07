import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

// 路由规则（完全适配日记本业务）
const routes = [
  // 登录页
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录 - 在线日记本' }
  },
  // 注册页
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册 - 在线日记本' }
  },
  // 主布局（需要登录才能访问）
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    redirect: '/diary/list',
    meta: { requiresAuth: true },
    children: [
      // 日记列表页
      {
        path: '/diary/list',
        name: 'DiaryList',
        component: () => import('@/views/diary/DiaryList.vue'),
        meta: { title: '我的日记 - 在线日记本' }
      },
      // 新增日记
      {
        path: '/diary/add',
        name: 'DiaryAdd',
        component: () => import('@/views/diary/DiaryEdit.vue'),
        meta: { title: '写日记 - 在线日记本' }
      },
      // 编辑日记
      {
        path: '/diary/edit/:id',
        name: 'DiaryEdit',
        component: () => import('@/views/diary/DiaryEdit.vue'),
        meta: { title: '编辑日记 - 在线日记本' }
      },
      // 回收站
      {
        path: '/diary/recycle',
        name: 'RecycleBin',
        component: () => import('@/views/diary/RecycleBin.vue'),
        meta: { title: '回收站 - 在线日记本' }
      },
      // 分类管理
      {
        path: '/category',
        name: 'Category',
        component: () => import('@/views/category/CategoryList.vue'),
        meta: { title: '分类管理 - 在线日记本' }
      },
      // 个人信息
      {
        path: '/user/info',
        name: 'UserInfo',
        component: () => import('@/views/user/UserInfo.vue'),
        meta: { title: '个人信息 - 在线日记本' }
      },
      // 修改密码
      {
        path: '/user/pwd',
        name: 'UpdatePwd',
        component: () => import('@/views/user/UpdatePwd.vue'),
        meta: { title: '修改密码 - 在线日记本' }
      }
    ]
  },
  // 404页面
  {
    path: '/:pathMatch(.*)*',
    redirect: '/login'
  }
]

// 创建路由实例
const router = createRouter({
  history: createWebHistory(),
  routes
})

// 全局前置守卫：登录校验
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  // 如果页面需要登录，且没有token，强制跳转登录页
  if (to.meta.requiresAuth && !userStore.token) {
    next('/login')
  } else {
    // 设置页面标题
    document.title = to.meta.title || '在线日记本'
    next()
  }
})

export default router