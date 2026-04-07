import { defineStore } from 'pinia'
import { ref, onMounted } from 'vue'

export const useThemeStore = defineStore('theme', () => {
  // 主题状态
  const currentTheme = ref('spring-monet')
  
  // 主题列表
  const themes = [
    { value: 'default', label: '默认主题' },
    { value: 'spring-day', label: '春日·简约' },
    { value: 'spring-monet', label: '春日·莫奈' },
    { value: 'summer-day', label: '夏日·简约' },
    { value: 'summer-monet', label: '夏日·莫奈' },
    { value: 'autumn-day', label: '秋日·简约' },
    { value: 'autumn-monet', label: '秋日·莫奈' },
    { value: 'winter-day', label: '冬日·简约' },
    { value: 'winter-monet', label: '冬日·莫奈' }
  ]
  
  // 切换主题
  const switchTheme = (theme) => {
    currentTheme.value = theme
    // 应用主题到 DOM
    document.documentElement.className = theme === 'default' ? '' : theme
    // 保存到 localStorage
    localStorage.setItem('diary-theme', theme)
  }
  
  // 初始化主题
  onMounted(() => {
    const savedTheme = localStorage.getItem('diary-theme')
    if (savedTheme) {
      switchTheme(savedTheme)
    }
  })
  
  return {
    currentTheme,
    themes,
    switchTheme
  }
})