import { defineStore } from 'pinia'
import { ref, onMounted, computed } from 'vue'

export const useBackgroundStore = defineStore('background', () => {
  // 当前季节
  const currentSeason = ref('spring')
  // 当前背景图索引
  const currentBackgroundIndex = ref(0)
  
  // 季节背景图配置
  const seasonBackgrounds = {
    spring: [
      { name: '春季背景1', value: 'spr.png' },
      { name: '春季背景2', value: 'spr1.png' },
      { name: '春季背景3', value: 'spr2.png' },
      { name: '春日·莫奈', value: 'spr_monet.png' }
    ],
    summer: [
      { name: '夏季背景1', value: 'sum.png' },
      { name: '夏季背景2', value: 'sum1.png' },
      { name: '夏季背景3', value: 'sum2.png' },
      { name: '夏日·莫奈', value: 'sum_monet.png' }
    ],
    autumn: [
      { name: '秋季背景1', value: 'aut.png' },
      { name: '秋季背景2', value: 'aut1.png' },
      { name: '秋季背景3', value: 'aut2.png' },
      { name: '秋日·莫奈', value: 'aut_monet.png' }
    ],
    winter: [
      { name: '冬季背景1', value: 'win.png' },
      { name: '冬季背景2', value: 'win1.png' },
      { name: '冬季背景3', value: 'win2.png' },
      { name: '冬日·莫奈', value: 'win_monet.png' }
    ]
  }
  
  // 季节选项
  const seasonOptions = [
    { label: '春季', value: 'spring' },
    { label: '夏季', value: 'summer' },
    { label: '秋季', value: 'autumn' },
    { label: '冬季', value: 'winter' }
  ]
  
  // 获取当前季节的背景图列表
  const currentBackgrounds = computed(() => seasonBackgrounds[currentSeason.value])
  
  // 计算当前背景图URL
  const currentBackgroundUrl = computed(() => {
    const backgrounds = seasonBackgrounds[currentSeason.value]
    if (backgrounds && backgrounds[currentBackgroundIndex.value]) {
      return `/bc/${backgrounds[currentBackgroundIndex.value].value}`
    }
    return ''
  })
  
  // 切换季节
  const switchSeason = (season) => {
    currentSeason.value = season
    currentBackgroundIndex.value = 0
    saveToLocalStorage()
  }
  
  // 切换背景图
  const switchBackground = (index) => {
    currentBackgroundIndex.value = index
    saveToLocalStorage()
  }
  
  // 保存到localStorage
  const saveToLocalStorage = () => {
    localStorage.setItem('diary-background', JSON.stringify({
      season: currentSeason.value,
      index: currentBackgroundIndex.value
    }))
  }
  
  // 从localStorage加载
  const loadFromLocalStorage = () => {
    const saved = localStorage.getItem('diary-background')
    if (saved) {
      try {
        const data = JSON.parse(saved)
        currentSeason.value = data.season || 'spring'
        currentBackgroundIndex.value = data.index || 0
      } catch (error) {
        console.error('Failed to load background from localStorage:', error)
      }
    }
  }
  
  // 初始化
  onMounted(() => {
    loadFromLocalStorage()
  })
  
  return {
    currentSeason,
    currentBackgroundIndex,
    currentBackgrounds,
    currentBackgroundUrl,
    seasonOptions,
    switchSeason,
    switchBackground,
    loadFromLocalStorage
  }
})