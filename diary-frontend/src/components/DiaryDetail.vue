<template>
  <div class="diary-detail-container">
    <el-card class="diary-detail-card">
      <!-- 顶部日期和写日记按钮 -->
      <div class="diary-detail-header">
        <h3 class="date-title">{{ dateTitle }}</h3>
        <el-button type="primary" @click="handleWriteDiary">写日记</el-button>
      </div>
      
      <!-- 无日记状态 -->
      <div v-if="!hasDiary" class="empty-state">
        <div class="empty-content">
          <div class="empty-icon">
            <el-icon class="icon-large"><Box /></el-icon>
          </div>
          <p class="empty-text">这一天还没有写日记呢</p>
          <el-button type="primary" @click="handleWriteDiary">写日记</el-button>
        </div>
      </div>
      
      <!-- 有日记状态 -->
      <div v-else class="diary-content-container">
        <div v-for="diary in diaries" :key="diary.id" class="diary-item">
          <div class="diary-meta-info">
            <span class="diary-date">{{ formatDiaryDate(diary.createTime) }}</span>
            <span class="category">{{ getCategoryName(diary.categoryId) }}</span>
            <span class="weather">{{ getWeatherLabel(diary.weather) }}</span>
            <span class="mood">{{ getMoodLabel(diary.mood) }}</span>
            <span class="state"><el-tag :type="diary.state === '已发布' ? 'success' : 'info'">{{ diary.state }}</el-tag></span>
          </div>
          <div class="diary-content-preview">{{ getPreviewContent(diary.content) }}</div>
          <div class="diary-actions" v-if="!isFutureDate">
            <el-button 
              type="primary" 
              text 
              @click="handleViewOrEdit(diary.id)"
            >
              {{ isToday ? '编辑' : '查看' }}
            </el-button>
            <el-button type="danger" text @click="handleDelete(diary.id)">
              删除
            </el-button>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { Box } from '@element-plus/icons-vue'
import { deleteDiaryAPI } from '@/api/diary'

// Props
const props = defineProps({
  date: {
    type: Date,
    required: true
  },
  diaries: {
    type: Array,
    default: () => []
  },
  categoryList: {
    type: Array,
    default: () => []
  }
})

const router = useRouter()

// 计算属性
const hasDiary = computed(() => props.diaries.length > 0)

const dateTitle = computed(() => {
  if (!props.date) return '日记详情'
  const d = new Date(props.date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${year}年${month}月${day}日 的日记`
})

const today = computed(() => {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  const selectedDate = new Date(props.date)
  selectedDate.setHours(0, 0, 0, 0)
  return today.getTime() === selectedDate.getTime()
})

const isToday = computed(() => today.value)

const isFutureDate = computed(() => {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  const selectedDate = new Date(props.date)
  selectedDate.setHours(0, 0, 0, 0)
  return selectedDate.getTime() > today.getTime()
})

// 天气选项（带表情符号）
const weatherOptions = [
  { label: '☀️', value: 'sunny' },
  { label: '⛅', value: 'cloudy' },
  { label: '🌧️', value: 'rainy' },
  { label: '❄️', value: 'snowy' },
  { label: '☁️', value: 'overcast' }
]

// 心情选项（带表情符号）
const moodOptions = [
  { label: '😊', value: 'happy' },
  { label: '😢', value: 'sad' },
  { label: '😌', value: 'calm' },
  { label: '😠', value: 'angry' },
  { label: '😰', value: 'anxious' }
]

// 获取天气标签
const getWeatherLabel = (value) => {
  const weather = weatherOptions.find(item => item.value === value)
  return weather ? weather.label : ''
}

// 获取心情标签
const getMoodLabel = (value) => {
  const mood = moodOptions.find(item => item.value === value)
  return mood ? mood.label : ''
}

// 获取分类名称
const getCategoryName = (categoryId) => {
  const category = props.categoryList.find(item => item.id === categoryId)
  return category ? category.categoryName : '未分类'
}

// 获取日记内容预览（只显示前几行）
const getPreviewContent = (content) => {
  if (!content) return ''
  // 移除HTML标签，获取纯文本
  const plainText = content.replace(/<[^>]*>/g, '')
  // 只显示前100个字符
  return plainText.length > 100 ? plainText.substring(0, 100) + '...' : plainText
}

// 处理写日记
const handleWriteDiary = () => {
  router.push('/diary/add')
}

// 处理查看或编辑日记
const handleViewOrEdit = (id) => {
  router.push(`/diary/edit/${id}`)
}

// 处理删除日记
const handleDelete = (id) => {
  ElMessageBox.confirm('确定要删除这篇日记吗？删除后无法恢复！', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await deleteDiaryAPI(id)
    ElMessage.success('删除成功')
    // 触发父组件刷新日记列表
    emit('diaryDeleted')
  }).catch(() => {})
}

// 格式化日记日期
const formatDiaryDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

// 事件
const emit = defineEmits(['diaryDeleted'])
</script>

<style scoped>
.diary-detail-container {
  margin-top: 20px;
}

.diary-detail-card {
  background-color: var(--background-color, #f9f3e9);
  border: 1px solid var(--border-color, #e8d8c3);
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

/* 顶部日期和写日记按钮 */
.diary-detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid var(--border-color, #e8d8c3);
}

.date-title {
  color: var(--text-color, #5c4b37);
  font-size: 16px;
  font-weight: 500;
  margin: 0;
}

/* 无日记状态 */
.empty-state {
  padding: 40px 0;
  text-align: center;
  background-color: rgba(255, 255, 255, 0.6);
  border-radius: 8px;
  margin: 0;
}

.empty-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.empty-icon {
  margin-bottom: 20px;
  opacity: 0.6;
}

.icon-large {
  font-size: 48px;
  color: var(--text-color, #8c7b68);
}

.empty-text {
  margin-bottom: 20px;
  color: var(--text-color, #8c7b68);
  font-size: 14px;
}

/* 有日记状态 */
.diary-content-container {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.diary-item {
  background-color: rgba(255, 255, 255, 0.8);
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 1px 4px 0 rgba(0, 0, 0, 0.05);
}

/* 日记元信息 */
.diary-meta-info {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 12px;
  font-size: 14px;
  color: var(--text-color, #8c7b68);
}

.diary-date {
  font-weight: 500;
  color: var(--text-color, #5c4b37);
}

.category, .weather, .mood {
  margin-right: 8px;
}

/* 日记内容预览 */
.diary-content-preview {
  margin-bottom: 16px;
  line-height: 1.6;
  color: var(--text-color, #5c4b37);
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
}

/* 日记操作按钮 */
.diary-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

/* 响应式设计 */
@media screen and (max-width: 768px) {
  .diary-detail-container {
    margin-top: 15px;
  }
  
  .date-title {
    font-size: 14px;
  }
  
  .diary-meta-info {
    gap: 8px;
    font-size: 12px;
  }
  
  .diary-actions {
    flex-direction: column;
    align-items: flex-end;
    gap: 8px;
  }
}

@media screen and (max-width: 480px) {
  .diary-detail-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
    padding-bottom: 10px;
  }
  
  .empty-state {
    padding: 30px 0;
  }
  
  .icon-large {
    font-size: 36px;
  }
}
</style>