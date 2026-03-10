import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore(
  'user',
  () => {
    // JWT令牌
    const token = ref('')
    // 用户详细信息
    const userInfo = ref({})

    // 设置Token
    const setToken = (newToken) => {
      token.value = newToken
    }

    // 设置用户信息
    const setUserInfo = (info) => {
      userInfo.value = info
    }

    // 清空用户信息（退出登录/Token过期）
    const clearUserInfo = () => {
      token.value = ''
      userInfo.value = {}
    }

    return {
      token,
      userInfo,
      setToken,
      setUserInfo,
      clearUserInfo
    }
  },
  {
    // 持久化存储，存在localStorage里
    persist: true
  }
)