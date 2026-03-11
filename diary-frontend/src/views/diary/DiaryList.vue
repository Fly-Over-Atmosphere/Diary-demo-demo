<template>
    <div class="diary-list-container">
      <el-card class="filter-card">
        <div class="filter-header">
          <div class="search-section">
            <el-form :model="searchForm" inline>
              <el-form-item label="查找日期">
                <el-input v-model="searchForm.date" placeholder="YYYY-MM 或 YYYY-MM-DD" style="width: 200px"></el-input>
              </el-form-item>
              <el-form-item label="日记分类">
                <el-select v-model="searchForm.categoryId" placeholder="全部分类" clearable style="width: 150px">
                  <el-option
                    v-for="item in categoryList"
                    :key="item.id"
                    :label="item.categoryName"
                    :value="item.id"
                  ></el-option>
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleSearch">查找</el-button>
                <el-button @click="resetSearch">重置</el-button>
              </el-form-item>
            </el-form>
          </div>
          <div class="add-btn">
            <el-button type="primary" @click="$router.push('/diary/add')">写日记</el-button>
          </div>
        </div>
      </el-card>

      <el-card class="calendar-card">
        <div class="calendar-header">
          <h2>我的日记日历</h2>
        </div>
        <el-calendar v-model="currentDate" @select="handleDateClick">
          <template #dateCell="{ date, data }">
            <div class="calendar-date" :class="{ 'has-diary': hasDiaryOnDate(date) }">
              <span class="date-text">{{ data.day }}</span>
              <span v-if="hasDiaryOnDate(date)" class="diary-indicator">📝</span>
            </div>
          </template>
        </el-calendar>
      </el-card>

      <el-card class="diary-content-card" v-if="selectedDate">
        <div class="content-header">
          <h3>{{ formatDate(selectedDate) }} 的日记</h3>
        </div>
        <div v-if="selectedDateDiaries.length > 0" class="diary-list">
          <div v-for="diary in selectedDateDiaries" :key="diary.id" class="diary-item">
            <div class="diary-header">
              <h4>{{ diary.title }}</h4>
              <div class="diary-meta">
                <span class="category">{{ getCategoryName(diary.categoryId) }}</span>
                <span class="weather">{{ getWeatherLabel(diary.weather) }}</span>
                <span class="mood">{{ getMoodLabel(diary.mood) }}</span>
                <span class="state"><el-tag :type="diary.state === '已发布' ? 'success' : 'info'">{{ diary.state }}</el-tag></span>
              </div>
            </div>
            <div class="diary-content">{{ diary.content }}</div>
            <div class="diary-actions">
              <el-button type="primary" text @click="handleEdit(diary.id)">编辑</el-button>
              <el-button type="danger" text @click="handleDelete(diary.id)">删除</el-button>
            </div>
          </div>
        </div>
        <div v-else class="no-diary">
          <p>这一天还没有写日记呢，快来记录你的心情吧！</p>
          <el-button type="primary" @click="$router.push('/diary/add')">写日记</el-button>
        </div>
      </el-card>
    </div>
  </template>
  
  <script setup>
  import { ref, onMounted, computed } from 'vue'
  import { useRouter } from 'vue-router'
  import { ElMessageBox, ElMessage } from 'element-plus'
  // 适配diary.js的API引用
  import { getDiaryListAPI, deleteDiaryAPI } from '@/api/diary'
  import { getCategoryListAPI } from '@/api/category'

  const router = useRouter()

  // 分类列表
  const categoryList = ref([])
  // 所有日记数据
  const allDiaries = ref([])
  // 当前选中的日期
  const selectedDate = ref(null)
  // 当前日历显示的日期
  const currentDate = ref(new Date())
  // 查找表单
  const searchForm = ref({
    date: '',
    categoryId: undefined
  })

  // 天气选项
  const weatherOptions = [
    { label: '晴天', value: 'sunny' },
    { label: '多云', value: 'cloudy' },
    { label: '雨天', value: 'rainy' },
    { label: '雪天', value: 'snowy' },
    { label: '阴天', value: 'overcast' }
  ]

  // 心情选项
  const moodOptions = [
    { label: '开心', value: 'happy' },
    { label: '难过', value: 'sad' },
    { label: '平静', value: 'calm' },
    { label: '愤怒', value: 'angry' },
    { label: '焦虑', value: 'anxious' }
  ]

  // 计算属性：选中日期的日记
  const selectedDateDiaries = computed(() => {
    if (!selectedDate.value) return []
    const dateStr = formatDate(selectedDate.value, 'YYYY-MM-DD')
    console.log('Filtering diaries for date:', dateStr)
    const filteredDiaries = allDiaries.value.filter(diary => {
      const diaryDate = formatDate(new Date(diary.createTime), 'YYYY-MM-DD')
      console.log('Diary date:', diaryDate, 'Matches:', diaryDate === dateStr)
      return diaryDate === dateStr && (!searchForm.value.categoryId || diary.categoryId === searchForm.value.categoryId)
    })
    console.log('Filtered diaries:', filteredDiaries)
    return filteredDiaries
  })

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
    const res = await getCategoryListAPI()
    categoryList.value = res.data
  }

  // 获取所有日记
  const getAllDiaries = async () => {
    const res = await getDiaryListAPI({ pageNum: 1, pageSize: 1000 })
    allDiaries.value = res.data.items
  }

  // 检查指定日期是否有日记
  const hasDiaryOnDate = (date) => {
    const dateStr = formatDate(date, 'YYYY-MM-DD')
    return allDiaries.value.some(diary => {
      const diaryDate = formatDate(new Date(diary.createTime), 'YYYY-MM-DD')
      return diaryDate === dateStr
    })
  }

  // 处理日期点击
  const handleDateClick = (date) => {
    // 确保date是一个Date对象
    const selected = new Date(date)
    selectedDate.value = selected
    currentDate.value = selected
    console.log('Selected date:', selectedDate.value)
  }

  // 处理查找
  const handleSearch = () => {
    const dateStr = searchForm.value.date
    if (!dateStr) {
      ElMessage.info('请输入日期')
      return
    }

    // 解析日期
    let targetDate
    if (dateStr.length === 7) { // YYYY-MM
      const [year, month] = dateStr.split('-')
      targetDate = new Date(year, month - 1, 1)
    } else if (dateStr.length === 10) { // YYYY-MM-DD
      targetDate = new Date(dateStr)
    } else {
      ElMessage.error('请输入正确的日期格式')
      return
    }

    if (isNaN(targetDate.getTime())) {
      ElMessage.error('请输入正确的日期')
      return
    }

    currentDate.value = targetDate
    selectedDate.value = targetDate
  }

  // 重置查找
  const resetSearch = () => {
    searchForm.value = {
      date: '',
      categoryId: undefined
    }
  }

  // 编辑日记
  const handleEdit = (id) => {
    router.push(`/diary/edit/${id}`)
  }

  // 删除日记
  const handleDelete = (id) => {
    ElMessageBox.confirm('确定要删除这篇日记吗？删除后无法恢复！', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(async () => {
      await deleteDiaryAPI(id)
      ElMessage.success('删除成功')
      getAllDiaries()
    }).catch(() => {})
  }

  // 格式化日期
  const formatDate = (date, format = 'YYYY年MM月DD日') => {
    if (!date) return ''
    const d = new Date(date)
    const year = d.getFullYear()
    const month = String(d.getMonth() + 1).padStart(2, '0')
    const day = String(d.getDate()).padStart(2, '0')

    return format
      .replace('YYYY', year)
      .replace('MM', month)
      .replace('DD', day)
  }

  // 页面加载时获取数据
  onMounted(async () => {
    await getCategoryList()
    await getAllDiaries()
  })
  </script>
  
  <style scoped>
  .diary-list-container {
    display: flex;
    flex-direction: column;
    gap: 20px;
    padding: 20px;
  }
  
  .filter-card {
    background-color: #f9f3e9;
    border: 1px solid #e8d8c3;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  }
  
  .filter-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    width: 100%;
  }
  
  .search-section {
    flex: 1;
  }
  
  .add-btn {
    margin-left: 20px;
  }
  
  .calendar-card {
    background-color: #f9f3e9;
    border: 1px solid #e8d8c3;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  }
  
  .calendar-header {
    text-align: center;
    margin-bottom: 20px;
  }
  
  .calendar-header h2 {
    color: #5c4b37;
    font-size: 24px;
    font-weight: 500;
  }
  
  :deep(.el-calendar) {
    background-color: transparent;
    border: none;
  }
  
  :deep(.el-calendar__header) {
    margin-bottom: 20px;
  }
  
  :deep(.el-calendar__body) {
    background-color: rgba(255, 255, 255, 0.8);
    border-radius: 8px;
    padding: 10px;
  }
  
  :deep(.el-calendar__weekdays) {
    color: #8c7b68;
  }
  
  .calendar-date {
    position: relative;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 80px;
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.3s ease;
  }
  
  .calendar-date:hover {
    background-color: #f0e6d2;
  }
  
  .calendar-date.has-diary {
    background-color: #e8d8c3;
  }
  
  .date-text {
    font-size: 16px;
    font-weight: 500;
  }
  
  .diary-indicator {
    position: absolute;
    bottom: 5px;
    font-size: 14px;
  }
  
  .diary-content-card {
    background-color: #f9f3e9;
    border: 1px solid #e8d8c3;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  }
  
  .content-header {
    margin-bottom: 20px;
    padding-bottom: 10px;
    border-bottom: 1px solid #e8d8c3;
  }
  
  .content-header h3 {
    color: #5c4b37;
    font-size: 18px;
    font-weight: 500;
  }
  
  .diary-list {
    display: flex;
    flex-direction: column;
    gap: 20px;
  }
  
  .diary-item {
    background-color: rgba(255, 255, 255, 0.8);
    border-radius: 8px;
    padding: 15px;
    box-shadow: 0 1px 4px 0 rgba(0, 0, 0, 0.05);
  }
  
  .diary-header {
    margin-bottom: 10px;
  }
  
  .diary-header h4 {
    color: #5c4b37;
    font-size: 16px;
    font-weight: 500;
    margin-bottom: 5px;
  }
  
  .diary-meta {
    display: flex;
    gap: 15px;
    font-size: 14px;
    color: #8c7b68;
  }
  
  .diary-content {
    margin-bottom: 15px;
    line-height: 1.6;
    color: #5c4b37;
  }
  
  .diary-actions {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
  }
  
  .no-diary {
    text-align: center;
    padding: 40px 0;
    color: #8c7b68;
  }
  
  .no-diary p {
    margin-bottom: 20px;
    font-size: 16px;
  }
  </style>