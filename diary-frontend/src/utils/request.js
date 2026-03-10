import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import router from '@/router'
import qs from 'qs'

// 创建axios实例
const request = axios.create({
  baseURL: '/api', // 和vite.config.js的代理对应，生产环境替换为后端域名
  timeout: 10000,
  // 全局默认序列化x-www-form-urlencoded格式
  transformRequest: [
    (data, headers) => {
      // 如果是FormData，直接返回
      if (data instanceof FormData) {
        return data
      }
      // 如果是json格式，直接返回
      if (headers['Content-Type'] === 'application/json') {
        return JSON.stringify(data)
      }
      // 默认x-www-form-urlencoded格式，匹配注册/登录接口
      headers['Content-Type'] = 'application/x-www-form-urlencoded'
      return qs.stringify(data)
    }
  ]
})

// 请求拦截器：自动携带JWT Token（严格匹配接口文档要求）
request.interceptors.request.use(
  (config) => {
    const userStore = useUserStore()
    // 如果有token，请求头自动添加Authorization，值为token
    if (userStore.token) {
      config.headers.Authorization = userStore.token
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器：统一处理业务结果和异常
request.interceptors.response.use(
  (response) => {
    const { code, message } = response.data
    // 业务成功：code=0，直接返回完整响应
    if (code === 0) {
      return response.data
    }
    // 业务失败：code=1，弹出错误提示，拒绝Promise
    ElMessage.error(message || '操作失败')
    return Promise.reject(new Error(message || '操作失败'))
  },
  (error) => {
    // 401未授权：token过期/无效，清空用户信息，跳转登录页（严格匹配接口文档要求）
    if (error.response?.status === 401) {
      const userStore = useUserStore()
      userStore.clearUserInfo()
      router.replace('/login')
      ElMessage.error('登录已过期，请重新登录')
    } else {
      // 其他异常
      ElMessage.error('网络异常，请稍后重试')
    }
    return Promise.reject(error)
  }
)

export default request