<template>
  <div class="recycle-bin-container">
    <el-card class="header-card">
      <div class="header-content">
        <h2>回收站</h2>
        <p class="tips">回收站中的日记将在30天后自动永久删除</p>
      </div>
    </el-card>

    <el-card class="diary-list-card" v-loading="loading">
      <div v-if="recycleBinList.length > 0" class="diary-list">
        <div v-for="diary in recycleBinList" :key="diary.id" class="diary-item">
          <div class="diary-header">
            <h4>{{ diary.title }}</h4>
            <div class="diary-meta">
              <span class="category">{{ getCategoryName(diary.categoryId) }}</span>
              <span class="weather">{{ getWeatherLabel(diary.weather) }}</span>
              <span class="mood">{{ getMoodLabel(diary.mood) }}</span>
              <span class="delete-time">删除时间: {{ formatDate(diary.deleteTime) }}</span>
            </div>
          </div>
          <div class="diary-content" v-html="diary.content"></div>
          <div class="diary-actions">
            <el-button type="primary" text @click="handleRestore(diary.id)">
              <el-icon><RefreshLeft /></el-icon> 恢复
            </el-button>
            <el-button type="danger" text @click="handlePermanentDelete(diary.id)">
              <el-icon><Delete /></el-icon> 永久删除
            </el-button>
          </div>
        </div>
      </div>
      <div v-else class="empty-state">
        <el-empty description="回收站是空的" />
      </div>

      <!-- 分页 -->
      <div class="pagination-container" v-if="total > 0">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :page-sizes="[5, 10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { RefreshLeft, Delete } from '@element-plus/icons-vue'
import { getRecycleBinListAPI, restoreDiaryAPI, permanentlyDeleteDiaryAPI } from '@/api/diary'
import { getCategoryListAPI } from '@/api/category'

// 加载状态
const loading = ref(false)
// 回收站列表
const recycleBinList = ref([])
// 分类列表
const categoryList = ref([])
// 分页参数
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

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
  const category = categoryList.value.find(item => item.id === categoryId)
  return category ? category.categoryName : '未分类'
}

// 获取分类列表
const getCategoryList = async () => {
  try {
    const res = await getCategoryListAPI()
    categoryList.value = res.data
  } catch (error) {
    console.error('获取分类列表失败', error)
  }
}

// 获取回收站列表
const getRecycleBinList = async () => {
  loading.value = true
  try {
    const res = await getRecycleBinListAPI({
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    recycleBinList.value = res.data.items
    total.value = res.data.total
  } catch (error) {
    ElMessage.error('获取回收站列表失败')
  } finally {
    loading.value = false
  }
}

// 恢复日记
const handleRestore = (id) => {
  ElMessageBox.confirm('确定要恢复这篇日记吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    try {
      await restoreDiaryAPI(id)
      ElMessage.success('恢复成功')
      getRecycleBinList()
    } catch (error) {
      ElMessage.error('恢复失败')
    }
  }).catch(() => {})
}

// 永久删除日记
const handlePermanentDelete = (id) => {
  ElMessageBox.confirm('确定要永久删除这篇日记吗？删除后无法恢复！', '警告', {
    confirmButtonText: '确定删除',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await permanentlyDeleteDiaryAPI(id)
      ElMessage.success('永久删除成功')
      getRecycleBinList()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

// 分页大小变化
const handleSizeChange = (val) => {
  pageSize.value = val
  pageNum.value = 1
  getRecycleBinList()
}

// 页码变化
const handleCurrentChange = (val) => {
  pageNum.value = val
  getRecycleBinList()
}

// 格式化日期
const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
}

// 页面加载时获取数据
onMounted(async () => {
  await getCategoryList()
  await getRecycleBinList()
})
</script>

<style scoped>
.recycle-bin-container {
  display: flex;
  flex-direction: column;
  gap: 15px;
  padding: 15px;
}

.header-card {
  background-color: #f9f3e9;
  border: 1px solid #e8d8c3;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.header-content {
  text-align: center;
}

.header-content h2 {
  color: #5c4b37;
  font-size: 20px;
  font-weight: 500;
  margin-bottom: 8px;
}

.tips {
  color: #8c7b68;
  font-size: 14px;
  margin: 0;
}

.diary-list-card {
  background-color: #f9f3e9;
  border: 1px solid #e8d8c3;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.diary-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.diary-item {
  background-color: rgba(255, 255, 255, 0.8);
  border-radius: 8px;
  padding: 15px;
  box-shadow: 0 1px 4px 0 rgba(0, 0, 0, 0.05);
  border-left: 4px solid #f56c6c;
}

.diary-header {
  margin-bottom: 10px;
}

.diary-header h4 {
  color: #5c4b37;
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 8px;
}

.diary-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  font-size: 12px;
  color: #8c7b68;
}

.delete-time {
  color: #f56c6c;
  font-weight: 500;
}

.diary-content {
  margin-bottom: 12px;
  line-height: 1.6;
  color: #5c4b37;
  font-size: 14px;
  max-height: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
}

.diary-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.empty-state {
  padding: 40px 0;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

/* 响应式设计 */
@media screen and (max-width: 768px) {
  .recycle-bin-container {
    padding: 10px;
    gap: 10px;
  }

  .header-content h2 {
    font-size: 18px;
  }

  .diary-item {
    padding: 12px;
  }

  .diary-meta {
    gap: 8px;
  }
}

@media screen and (max-width: 480px) {
  .recycle-bin-container {
    padding: 8px;
  }

  .diary-actions {
    flex-direction: column;
    align-items: flex-end;
  }
}
</style>
