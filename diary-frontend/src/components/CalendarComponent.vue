<template>
  <div class="calendar-component">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>主题日历</span>
          <el-select 
            v-model="currentTheme" 
            placeholder="选择主题" 
            size="small"
            @change="handleThemeChange"
          >
            <el-option 
              v-for="theme in themes" 
              :key="theme.value" 
              :label="theme.label" 
              :value="theme.value"
            />
          </el-select>
        </div>
      </template>
      <div class="calendar-container">
        <el-calendar v-model="selectedDate">
          <template #dateCell="{ date, data }">
            <div class="calendar-date-cell">
              <span :class="{
                'is-today': data.isToday,
                'is-selected': isDateSelected(date),
                'is-other-month': data.isOtherMonth
              }">
                {{ data.day }}
              </span>
            </div>
          </template>
        </el-calendar>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useThemeStore } from '@/store/theme'

const themeStore = useThemeStore()

// 选中日期
const selectedDate = ref(new Date())

// 当前主题
const currentTheme = computed({
  get: () => themeStore.currentTheme,
  set: (value) => themeStore.switchTheme(value)
})

// 主题列表
const themes = computed(() => themeStore.themes)

// 处理主题切换
const handleThemeChange = (value) => {
  themeStore.switchTheme(value)
}

// 检查日期是否被选中
const isDateSelected = (date) => {
  if (!selectedDate.value) return false
  const selected = new Date(selectedDate.value)
  const current = new Date(date)
  return selected.getFullYear() === current.getFullYear() &&
         selected.getMonth() === current.getMonth() &&
         selected.getDate() === current.getDate()
}

// 初始化
onMounted(() => {
  // 从 localStorage 加载主题
  const savedTheme = localStorage.getItem('diary-theme')
  if (savedTheme) {
    themeStore.switchTheme(savedTheme)
  }
})
</script>

<style scoped>
.calendar-component {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.calendar-container {
  margin-top: 20px;
}

.calendar-date-cell {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 40px;
  border-radius: 4px;
  transition: all 0.3s ease;
}

.calendar-date-cell:hover {
  background-color: var(--calendar-date-hover) !important;
}

.calendar-date-cell .is-today {
  background-color: var(--calendar-today) !important;
  color: var(--calendar-today-text) !important;
  border-radius: 4px;
  font-weight: 600;
}

.calendar-date-cell .is-selected {
  background-color: var(--calendar-selected) !important;
  color: var(--calendar-selected-text) !important;
  border-radius: 4px;
  font-weight: 600;
}

.calendar-date-cell .is-other-month {
  opacity: 0.5;
}
</style>