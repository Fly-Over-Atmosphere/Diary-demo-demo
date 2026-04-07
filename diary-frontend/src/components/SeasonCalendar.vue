<template>
  <el-card class="calendar-card">
    <template #header>
      <div class="calendar-header">
        <h2>我的日记日历</h2>
      </div>
    </template>
    
    <!-- 日历容器 -->
    <div class="calendar-container" :style="calendarStyle">
      <div v-if="themeStore.currentTheme.includes('monet')" class="background-overlay"></div>
      <el-calendar v-model="currentDate" @update:model-value="handleCalendarDateClick">
        <template #dateCell="{ date, data }">
          <div
            class="calendar-date"
            :class="{ 'has-diary': hasDiaryOnDate(date) }"
          >
            <span class="date-text">{{ data.day }}</span>
            <span v-if="hasDiaryOnDate(date)" class="diary-indicator">📝</span>
          </div>
        </template>
      </el-calendar>
    </div>
  </el-card>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useBackgroundStore } from '@/store/background'
import { useThemeStore } from '@/store/theme'

const backgroundStore = useBackgroundStore()
const themeStore = useThemeStore()

// 日历相关
const currentDate = ref(new Date())
const selectedDate = ref(null)

// 背景相关
const currentBackgroundUrl = computed(() => {
  const url = backgroundStore.currentBackgroundUrl
  console.log('Background URL:', url)
  return url
})

// 计算日历容器样式
const calendarStyle = computed(() => {
  // 所有带有“莫奈”字样的主题都有背景
  if (themeStore.currentTheme.includes('monet')) {
    return {
      backgroundImage: currentBackgroundUrl.value ? `url(${currentBackgroundUrl.value})` : ''
    }
  }
  return {}
})

// 根据主题更新背景图
const updateBackgroundFromTheme = (theme) => {
  console.log('Updating background for theme:', theme)
  switch (theme) {
    case 'spring-monet':
      console.log('Switching to spring monet')
      backgroundStore.switchSeason('spring')
      backgroundStore.switchBackground(3) // 春日·莫奈
      break
    case 'summer-monet':
      console.log('Switching to summer monet')
      backgroundStore.switchSeason('summer')
      backgroundStore.switchBackground(3) // 夏日·莫奈
      break
    case 'autumn-monet':
      console.log('Switching to autumn monet')
      backgroundStore.switchSeason('autumn')
      backgroundStore.switchBackground(3) // 秋日·莫奈
      break
    case 'winter-monet':
      console.log('Switching to winter monet')
      backgroundStore.switchSeason('winter')
      backgroundStore.switchBackground(3) // 冬日·莫奈
      break
  }
}

// 定义事件
const emit = defineEmits(['dateClick'])

// 处理日历日期点击
const handleCalendarDateClick = (date) => {
  selectedDate.value = new Date(date)
  currentDate.value = selectedDate.value
  // 向父组件发送日期点击事件
  emit('dateClick', selectedDate.value)
}

// 检查指定日期是否有日记（示例实现，实际项目中需要从API获取）
const hasDiaryOnDate = (date) => {
  // 这里可以根据实际需求实现日记检查逻辑
  return false
}

// 监听主题变化，自动切换背景图
watch(() => themeStore.currentTheme, (newTheme) => {
  console.log('Theme changed:', newTheme)
  updateBackgroundFromTheme(newTheme)
}, { immediate: true })

// 初始化
onMounted(() => {
  // 加载本地存储的背景设置
  backgroundStore.loadFromLocalStorage()
  // 根据当前主题更新背景图
  updateBackgroundFromTheme(themeStore.currentTheme)
})
</script>

<style scoped>
.calendar-card {
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

.calendar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background-color: rgba(255, 255, 255, 0.9);
  border-bottom: 1px solid #e8d8c3;
}

.calendar-header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 500;
  color: #303133;
}

.background-controls {
  display: flex;
  align-items: center;
  gap: 10px;
}

.calendar-container {
  position: relative;
  min-height: 400px;
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  border-radius: 0 0 8px 8px;
  overflow: hidden;
  padding: 0;
}

:deep(.el-calendar) {
  background: transparent !important;
  border: none !important;
}

:deep(.el-calendar__header) {
  background: rgba(255, 255, 255, 0.8) !important;
  border-bottom: 1px solid rgba(0, 0, 0, 0.1) !important;
}

:deep(.el-calendar__body) {
  background: rgba(255, 255, 255, 0.6) !important;
  border-radius: 0 0 8px 8px;
}

:deep(.el-calendar__weekdays) {
  background: rgba(255, 255, 255, 0.8) !important;
  border-bottom: 1px solid rgba(0, 0, 0, 0.1) !important;
}

.calendar-date {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 60px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  z-index: 10;
  background: rgba(255, 255, 255, 0.7);
}

.calendar-date:hover {
  background: rgba(255, 255, 255, 0.9) !important;
  transform: scale(1.05);
}

.calendar-date:active {
  transform: scale(0.95);
}

.calendar-date.has-diary {
  background: rgba(255, 255, 255, 0.9) !important;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.background-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.2); /* 白色遮罩，增强文字可读性 */
  z-index: 1;
  pointer-events: none;
}

:deep(.el-calendar) {
  position: relative;
  z-index: 2;
  background: transparent;
  border: none;
}

:deep(.el-calendar__header) {
  background: rgba(255, 255, 255, 0.8);
  border-radius: 8px 8px 0 0;
  margin-bottom: 0;
  padding: 15px;
}

:deep(.el-calendar__body) {
  background: rgba(255, 255, 255, 0.6);
  border-radius: 0 0 8px 8px;
  padding: 15px;
}

:deep(.el-calendar__weekdays) {
  background: rgba(255, 255, 255, 0.8);
  border-bottom: 1px solid rgba(0, 0, 0, 0.1);
}

:deep(.el-calendar__weekdays th) {
  color: #303133;
  font-weight: 600;
}

.calendar-date {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 60px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  z-index: 10;
}

.calendar-date:hover {
  background-color: rgba(255, 255, 255, 0.8);
  transform: scale(1.05);
}

.calendar-date:active {
  transform: scale(0.95);
}

.calendar-date.has-diary {
  background-color: rgba(255, 255, 255, 0.9);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.date-text {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.diary-indicator {
  position: absolute;
  bottom: 3px;
  font-size: 12px;
}

:deep(.el-calendar-day.is-today) {
  background-color: rgba(64, 158, 255, 0.8) !important;
  color: white !important;
  border-radius: 8px;
  font-weight: 600;
}

:deep(.el-calendar-day.is-selected) {
  background-color: rgba(103, 194, 58, 0.8) !important;
  color: white !important;
  border-radius: 8px;
  font-weight: 600;
}

:deep(.el-calendar-day.is-other-month) {
  opacity: 0.5;
}

/* 响应式设计 */
@media screen and (max-width: 768px) {
  .calendar-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .background-controls {
    width: 100%;
    justify-content: space-between;
  }
  
  .calendar-date {
    height: 50px;
  }
  
  .date-text {
    font-size: 12px;
  }
  
  .diary-indicator {
    font-size: 10px;
  }
}

/* 平滑过渡 */
.calendar-container,
.background-overlay,
:deep(.el-calendar),
:deep(.el-calendar__header),
:deep(.el-calendar__body) {
  transition: all 0.5s ease;
}
</style>