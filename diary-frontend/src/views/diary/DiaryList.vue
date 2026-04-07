<template>
    <div class="diary-list-container">
      <el-card class="filter-card">
        <div class="filter-header">
          <div class="search-section">
            <el-form :model="searchForm" inline>
              <el-form-item label="查找日期">
                <el-input v-model="searchForm.date" placeholder="如：2025 或 2025-03 或 2025-03-01" style="width: 260px"></el-input>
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

      <!-- 季节日历组件 -->
      <SeasonCalendar @dateClick="handleCalendarDateClick" />

      <!-- 日记显示区域 -->
      <DiaryDetail 
        v-if="selectedDate" 
        :date="selectedDate" 
        :diaries="selectedDateDiaries" 
        :category-list="categoryList"
        @diary-deleted="getAllDiaries"
      />

      <!-- 统计总结区域 -->
      <el-card class="stats-card">
        <div class="stats-header">
          <h2>日记统计</h2>
          <div class="stats-tabs">
            <el-radio-group v-model="statsMode" size="small">
              <el-radio-button label="month">月度总结</el-radio-button>
              <el-radio-button label="year">年度总结</el-radio-button>
            </el-radio-group>
            <el-date-picker
              v-if="statsMode === 'month'"
              v-model="statsDate"
              type="month"
              placeholder="选择月份"
              size="small"
              style="width: 140px; margin-left: 10px;"
            />
            <el-date-picker
              v-else
              v-model="statsDate"
              type="year"
              placeholder="选择年份"
              size="small"
              style="width: 120px; margin-left: 10px;"
            />
          </div>
        </div>

        <!-- 统计概览 -->
        <div class="stats-overview">
          <div class="stat-item">
            <div class="stat-value">{{ statsData.totalDays }}</div>
            <div class="stat-label">写日记天数</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">{{ statsData.totalDiaries }}</div>
            <div class="stat-label">日记总数</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">{{ statsData.avgMood }}</div>
            <div class="stat-label">平均心情</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">{{ statsData.mostWeather }}</div>
            <div class="stat-label">最多天气</div>
          </div>
        </div>

        <!-- 图表区域 -->
        <div class="charts-container">
          <div class="chart-item">
            <h4>心情分布</h4>
            <div ref="moodChartRef" class="chart"></div>
          </div>
          <div class="chart-item">
            <h4>天气分布</h4>
            <div ref="weatherChartRef" class="chart"></div>
          </div>
        </div>

        <!-- 写日记热力图 -->
        <div class="heatmap-container">
          <h4>写日记热力图</h4>
          <div ref="heatmapChartRef" class="heatmap-chart"></div>
        </div>
      </el-card>

      <!-- 日记详情弹窗 -->
      <el-dialog
        v-model="dialogVisible"
        :title="searchForm.date ? `查找结果：${searchForm.date}` : dialogTitle"
        width="700px"
        destroy-on-close
        class="diary-dialog"
      >
        <div v-if="filteredDiaries.length > 0" class="diary-list">
          <div v-for="diary in filteredDiaries" :key="diary.id" class="diary-item">
            <div class="diary-header">
              <h4>{{ diary.title }}</h4>
              <div class="diary-meta">
                <span class="date">{{ formatDate(new Date(diary.createTime), 'YYYY-MM-DD') }}</span>
                <span class="category">{{ getCategoryName(diary.categoryId) }}</span>
                <span class="weather">{{ getWeatherLabel(diary.weather) }}</span>
                <span class="mood">{{ getMoodLabel(diary.mood) }}</span>
                <span class="state"><el-tag :type="diary.state === '已发布' ? 'success' : 'info'">{{ diary.state }}</el-tag></span>
              </div>
            </div>
            <div class="diary-content" v-html="diary.content"></div>
            <div class="diary-actions">
              <el-button type="primary" text @click="handleEdit(diary.id)">编辑</el-button>
              <el-button type="danger" text @click="handleDeleteFromDialog(diary.id)">删除</el-button>
            </div>
          </div>
        </div>
        <div v-else class="no-diary">
          <el-empty :description="searchForm.date ? `没有找到 ${searchForm.date} 的日记` : '这一天还没有写日记呢'">
            <el-button type="primary" @click="handleWriteDiary">写日记</el-button>
          </el-empty>
        </div>
      </el-dialog>
    </div>
  </template>
  
  <script setup>
  import { ref, onMounted, computed, watch, nextTick } from 'vue'
  import { useRouter } from 'vue-router'
  import { ElMessageBox, ElMessage } from 'element-plus'
  import * as echarts from 'echarts'
  // 适配diary.js的API引用
  import { getDiaryListAPI, deleteDiaryAPI } from '@/api/diary'
  import { getCategoryListAPI } from '@/api/category'
  import { useThemeStore } from '@/store/theme'
  import SeasonCalendar from '@/components/SeasonCalendar.vue'
  import DiaryDetail from '@/components/DiaryDetail.vue'

  const router = useRouter()
  const themeStore = useThemeStore()

  // 统计相关
  const statsMode = ref('month')
  const statsDate = ref(new Date())
  const moodChartRef = ref(null)
  const weatherChartRef = ref(null)
  const heatmapChartRef = ref(null)
  let moodChart = null
  let weatherChart = null
  let heatmapChart = null

  // 统计数据
  const statsData = computed(() => {
    const diaries = getStatsDiaries()
    return calculateStats(diaries)
  })

  // 获取统计范围内的日记
  const getStatsDiaries = () => {
    if (!statsDate.value) return []

    const year = statsDate.value.getFullYear()
    const month = statsDate.value.getMonth()

    return allDiaries.value.filter(diary => {
      const diaryDate = new Date(diary.createTime)
      const diaryYear = diaryDate.getFullYear()
      const diaryMonth = diaryDate.getMonth()

      if (statsMode.value === 'month') {
        return diaryYear === year && diaryMonth === month
      } else {
        return diaryYear === year
      }
    })
  }

  // 计算统计数据
  const calculateStats = (diaries) => {
    if (diaries.length === 0) {
      return {
        totalDays: 0,
        totalDiaries: 0,
        avgMood: '-',
        mostWeather: '-'
      }
    }

    // 写日记天数（去重）
    const uniqueDays = new Set(diaries.map(d => formatDate(new Date(d.createTime), 'YYYY-MM-DD')))
    const totalDays = uniqueDays.size
    const totalDiaries = diaries.length

    // 心情统计
    const moodCount = {}
    diaries.forEach(d => {
      if (d.mood) {
        moodCount[d.mood] = (moodCount[d.mood] || 0) + 1
      }
    })

    // 计算平均心情（将心情转换为数值）
    const moodValues = { happy: 5, calm: 4, anxious: 3, sad: 2, angry: 1 }
    let moodSum = 0
    let moodTotal = 0
    diaries.forEach(d => {
      if (d.mood && moodValues[d.mood]) {
        moodSum += moodValues[d.mood]
        moodTotal++
      }
    })
    const avgMoodValue = moodTotal > 0 ? (moodSum / moodTotal).toFixed(1) : '-'

    // 天气统计
    const weatherCount = {}
    diaries.forEach(d => {
      if (d.weather) {
        weatherCount[d.weather] = (weatherCount[d.weather] || 0) + 1
      }
    })

    // 找出最多的天气
    let mostWeather = '-'
    let maxWeatherCount = 0
    Object.entries(weatherCount).forEach(([weather, count]) => {
      if (count > maxWeatherCount) {
        maxWeatherCount = count
        mostWeather = getWeatherLabel(weather)
      }
    })

    return {
      totalDays,
      totalDiaries,
      avgMood: avgMoodValue,
      mostWeather
    }
  }

  // 初始化图表
  const initCharts = () => {
    if (moodChartRef.value && !moodChart) {
      moodChart = echarts.init(moodChartRef.value)
    }
    if (weatherChartRef.value && !weatherChart) {
      weatherChart = echarts.init(weatherChartRef.value)
    }
    if (heatmapChartRef.value && !heatmapChart) {
      heatmapChart = echarts.init(heatmapChartRef.value)
    }
  }

  // 更新图表
  const updateCharts = () => {
    if (!moodChart || !weatherChart || !heatmapChart) return

    const diaries = getStatsDiaries()

    // 心情分布饼图
    const moodCount = {}
    diaries.forEach(d => {
      if (d.mood) {
        const label = getMoodLabel(d.mood)
        moodCount[label] = (moodCount[label] || 0) + 1
      }
    })

    const moodData = Object.entries(moodCount).map(([name, value]) => ({ name, value }))
    moodChart.setOption({
      tooltip: { trigger: 'item' },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: { show: true, formatter: '{b}: {c}' },
        data: moodData.length > 0 ? moodData : [{ name: '无数据', value: 1 }]
      }]
    })

    // 天气分布柱状图
    const weatherCount = {}
    diaries.forEach(d => {
      if (d.weather) {
        const label = getWeatherLabel(d.weather)
        weatherCount[label] = (weatherCount[label] || 0) + 1
      }
    })

    const weatherData = Object.entries(weatherCount).map(([name, value]) => ({ name, value }))
    weatherChart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: {
        type: 'category',
        data: weatherData.map(d => d.name),
        axisLabel: { interval: 0, rotate: 30 }
      },
      yAxis: { type: 'value', minInterval: 1 },
      series: [{
        type: 'bar',
        data: weatherData.map(d => d.value),
        itemStyle: { color: '#8c7b68' }
      }]
    })

    // 写日记热力图
    updateHeatmap(diaries)
  }

  // 更新热力图
  const updateHeatmap = (diaries) => {
    const year = statsDate.value.getFullYear()
    const data = []

    diaries.forEach(d => {
      const date = new Date(d.createTime)
      const dateStr = formatDate(date, 'YYYY-MM-DD')
      const existing = data.find(item => item[0] === dateStr)
      if (existing) {
        existing[1]++
      } else {
        data.push([dateStr, 1])
      }
    })

    const option = {
      tooltip: {
        formatter: function (p) {
          return p.data[0] + ': ' + p.data[1] + '篇日记'
        }
      },
      visualMap: {
        min: 0,
        max: 10,
        type: 'piecewise',
        show: false,
        pieces: [
          { min: 1, max: 1, color: '#c6e48b' },
          { min: 2, max: 3, color: '#7bc96f' },
          { min: 4, max: 5, color: '#239a3b' },
          { min: 6, color: '#196127' }
        ]
      },
      calendar: {
        top: 30,
        left: 30,
        right: 30,
        cellSize: ['auto', 13],
        range: statsMode.value === 'month'
          ? [formatDate(statsDate.value, 'YYYY-MM')]
          : String(year),
        itemStyle: {
          borderWidth: 0.5
        },
        yearLabel: { show: false },
        dayLabel: { firstDay: 1, nameMap: 'cn' },
        monthLabel: { nameMap: 'cn' }
      },
      series: {
        type: 'heatmap',
        coordinateSystem: 'calendar',
        data: data
      }
    }

    heatmapChart.setOption(option, true)
  }

  // 监听统计模式变化
  watch([statsMode, statsDate], () => {
    nextTick(() => {
      updateCharts()
    })
  }, { immediate: true })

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
  // 弹窗显示状态
  const dialogVisible = ref(false)
  // 弹窗标题
  const dialogTitle = computed(() => {
    return selectedDate.value ? `${formatDate(selectedDate.value)} 的日记` : '日记详情'
  })

  // 主题相关
  const currentTheme = computed({
    get: () => themeStore.currentTheme,
    set: (value) => themeStore.switchTheme(value)
  })

  const themes = computed(() => themeStore.themes)

  const handleThemeChange = (value) => {
    themeStore.switchTheme(value)
  }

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

  // 处理日历日期单元格点击
  const handleCalendarDateClick = (date) => {
    console.log('Calendar date clicked:', date)

    // 确保date是一个Date对象
    const selected = new Date(date)

    if (isNaN(selected.getTime())) {
      console.error('Invalid date:', date)
      return
    }

    selectedDate.value = selected
    currentDate.value = selected

    // 格式化日期为 YYYY-MM-DD 格式并填充到查找输入框
    const formattedDate = formatDate(selected, 'YYYY-MM-DD')
    searchForm.value.date = formattedDate

    console.log('Selected date:', selectedDate.value)
    console.log('Formatted date:', formattedDate)

    // 滚动到日记显示区域
    setTimeout(() => {
      const diaryDisplayCard = document.querySelector('.diary-display-card')
      if (diaryDisplayCard) {
        diaryDisplayCard.scrollIntoView({ behavior: 'smooth', block: 'start' })
      }
    }, 100)
  }

  // 处理查找 - 支持模糊查找（年、年月、年月日）
  const handleSearch = () => {
    const dateStr = searchForm.value.date.trim()
    if (!dateStr) {
      ElMessage.info('请输入日期')
      return
    }

    // 解析日期 - 支持多种格式
    let targetDate
    let searchMode = '' // 'year', 'month', 'day'

    // 纯数字年份 (YYYY)
    if (/^\d{4}$/.test(dateStr)) {
      const year = parseInt(dateStr)
      targetDate = new Date(year, 0, 1)
      searchMode = 'year'
    }
    // 年月格式 (YYYY-MM)
    else if (/^\d{4}-\d{1,2}$/.test(dateStr)) {
      const [year, month] = dateStr.split('-')
      targetDate = new Date(parseInt(year), parseInt(month) - 1, 1)
      searchMode = 'month'
    }
    // 年月日格式 (YYYY-MM-DD)
    else if (/^\d{4}-\d{1,2}-\d{1,2}$/.test(dateStr)) {
      targetDate = new Date(dateStr)
      searchMode = 'day'
    }
    // 尝试解析其他格式
    else {
      targetDate = new Date(dateStr)
      if (!isNaN(targetDate.getTime())) {
        searchMode = 'day'
      }
    }

    if (isNaN(targetDate.getTime())) {
      ElMessage.error('请输入正确的日期格式，如：2025 或 2025-03 或 2025-03-01')
      return
    }

    currentDate.value = targetDate
    selectedDate.value = targetDate

    // 根据查找模式过滤日记
    filterDiariesByDate(dateStr, searchMode)

    // 打开弹窗显示搜索结果
    dialogVisible.value = true
  }

  // 根据日期过滤日记
  const filteredDiaries = ref([])
  const filterDiariesByDate = (dateStr, mode) => {
    if (!dateStr) {
      filteredDiaries.value = []
      return
    }

    filteredDiaries.value = allDiaries.value.filter(diary => {
      const diaryDate = new Date(diary.createTime)
      const diaryYear = diaryDate.getFullYear()
      const diaryMonth = diaryDate.getMonth() + 1
      const diaryDay = diaryDate.getDate()

      if (mode === 'year') {
        // 按年查找
        return diaryYear === parseInt(dateStr)
      } else if (mode === 'month') {
        // 按月查找
        const [year, month] = dateStr.split('-')
        return diaryYear === parseInt(year) && diaryMonth === parseInt(month)
      } else {
        // 按日查找
        const targetDate = new Date(dateStr)
        return formatDate(diaryDate, 'YYYY-MM-DD') === formatDate(targetDate, 'YYYY-MM-DD')
      }
    })

    console.log('查找模式:', mode, '日期:', dateStr, '结果数:', filteredDiaries.value.length)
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

  // 从弹窗中删除日记
  const handleDeleteFromDialog = async (id) => {
    try {
      await ElMessageBox.confirm('确定要删除这篇日记吗？删除后无法恢复！', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
      await deleteDiaryAPI(id)
      ElMessage.success('删除成功')
      // 刷新日记列表
      await getAllDiaries()
      // 如果删除后当天没有日记了，关闭弹窗
      if (selectedDateDiaries.value.length === 0) {
        dialogVisible.value = false
      }
    } catch (error) {
      // 用户取消删除，不做处理
    }
  }

  // 写日记按钮点击（从弹窗中）
  const handleWriteDiary = () => {
    dialogVisible.value = false
    router.push('/diary/add')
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
    // 初始化图表
    nextTick(() => {
      initCharts()
      updateCharts()
    })
  })
  </script>
  
  <style scoped>
  .diary-list-container {
    display: flex;
    flex-direction: column;
    gap: 15px;
    padding: 15px;
  }
  
  .filter-card {
    background-color: var(--background-color, #f9f3e9);
    border: 1px solid var(--border-color, #e8d8c3);
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
    transition: all 0.3s ease;
  }

  .filter-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    width: 100%;
    flex-wrap: wrap;
    gap: 10px;
  }

  .search-section {
    flex: 1;
    min-width: 200px;
  }

  .add-btn {
    margin-left: 0;
  }

  .calendar-card {
    background-color: var(--background-color, #f9f3e9);
    border: 1px solid var(--border-color, #e8d8c3);
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
    margin-bottom: 20px;
    transition: all 0.3s ease;
  }

  .diary-display-card {
    background-color: var(--background-color, #f9f3e9);
    border: 1px solid var(--border-color, #e8d8c3);
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
    margin-top: 20px;
    transition: all 0.3s ease;
  }

  .diary-display-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    padding-bottom: 15px;
    border-bottom: 2px solid #e8d8c3;
  }

  .diary-display-header h3 {
    color: #5c4b37;
    font-size: 18px;
    font-weight: 500;
    margin: 0;
  }
  
  .calendar-header {
    text-align: center;
    margin-bottom: 15px;
  }
  
  .calendar-header h2 {
    color: #5c4b37;
    font-size: 20px;
    font-weight: 500;
  }

  /* 统计卡片样式 */
  .stats-card {
    background-color: var(--background-color, #f9f3e9);
    border: 1px solid var(--border-color, #e8d8c3);
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
    margin-top: 20px;
    transition: all 0.3s ease;
  }

  .stats-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    padding-bottom: 15px;
    border-bottom: 2px solid #e8d8c3;
    flex-wrap: wrap;
    gap: 10px;
  }

  .stats-header h2 {
    color: #5c4b37;
    font-size: 18px;
    font-weight: 500;
    margin: 0;
  }

  .stats-tabs {
    display: flex;
    align-items: center;
  }

  .stats-overview {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 20px;
    margin-bottom: 30px;
  }

  .stat-item {
    text-align: center;
    padding: 15px;
    background-color: rgba(255, 255, 255, 0.6);
    border-radius: 8px;
    border: 1px solid #e8d8c3;
  }

  .stat-value {
    font-size: 28px;
    font-weight: bold;
    color: #8c7b68;
    margin-bottom: 5px;
  }

  .stat-label {
    font-size: 14px;
    color: #8c7b68;
  }

  .charts-container {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 20px;
    margin-bottom: 30px;
  }

  .chart-item {
    background-color: rgba(255, 255, 255, 0.6);
    border-radius: 8px;
    padding: 15px;
    border: 1px solid #e8d8c3;
  }

  .chart-item h4 {
    color: #5c4b37;
    font-size: 14px;
    margin: 0 0 10px 0;
    text-align: center;
  }

  .chart {
    height: 200px;
  }

  .heatmap-container {
    background-color: rgba(255, 255, 255, 0.6);
    border-radius: 8px;
    padding: 15px;
    border: 1px solid #e8d8c3;
  }

  .heatmap-container h4 {
    color: #5c4b37;
    font-size: 14px;
    margin: 0 0 10px 0;
    text-align: center;
  }

  .heatmap-chart {
    height: 200px;
  }

  @media (max-width: 768px) {
    .stats-overview {
      grid-template-columns: repeat(2, 1fr);
    }

    .charts-container {
      grid-template-columns: 1fr;
    }
  }

  :deep(.el-calendar) {
    background-color: transparent;
    border: none;
  }
  
  :deep(.el-calendar__header) {
    margin-bottom: 15px;
  }
  
  :deep(.el-calendar__body) {
    background-color: rgba(255, 255, 255, 0.8);
    border-radius: 8px;
    padding: 8px;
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
    height: 60px;
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.3s ease;
    pointer-events: auto;
    z-index: 10;
  }

  .calendar-date:hover {
    background-color: #f0e6d2;
    transform: scale(1.05);
  }

  .calendar-date:active {
    transform: scale(0.95);
  }
  
  .calendar-date.has-diary {
    background-color: #e8d8c3;
  }
  
  .date-text {
    font-size: 14px;
    font-weight: 500;
  }
  
  .diary-indicator {
    position: absolute;
    bottom: 3px;
    font-size: 12px;
  }
  
  .diary-content-card {
    background-color: #f9f3e9;
    border: 1px solid #e8d8c3;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  }
  
  .content-header {
    margin-bottom: 15px;
    padding-bottom: 10px;
    border-bottom: 1px solid #e8d8c3;
  }
  
  .content-header h3 {
    color: #5c4b37;
    font-size: 16px;
    font-weight: 500;
  }
  
  .diary-list {
    display: flex;
    flex-direction: column;
    gap: 15px;
  }
  
  .diary-item {
    background-color: rgba(255, 255, 255, 0.8);
    border-radius: 8px;
    padding: 12px;
    box-shadow: 0 1px 4px 0 rgba(0, 0, 0, 0.05);
  }
  
  .diary-header {
    margin-bottom: 8px;
  }
  
  .diary-header h4 {
    color: #5c4b37;
    font-size: 14px;
    font-weight: 500;
    margin-bottom: 5px;
  }
  
  .diary-meta {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
    font-size: 12px;
    color: #8c7b68;
  }
  
  .diary-content {
    margin-bottom: 12px;
    line-height: 1.6;
    color: #5c4b37;
    font-size: 14px;
  }
  
  .diary-actions {
    display: flex;
    justify-content: flex-end;
    gap: 8px;
  }
  
  .no-diary {
    text-align: center;
    padding: 30px 0;
    color: #8c7b68;
  }
  
  .no-diary p {
    margin-bottom: 15px;
    font-size: 14px;
  }

  /* 弹窗样式 */
  :deep(.diary-dialog .el-dialog__header) {
    background-color: #f9f3e9;
    border-bottom: 1px solid #e8d8c3;
    margin-right: 0;
    padding: 15px 20px;
  }

  :deep(.diary-dialog .el-dialog__title) {
    color: #5c4b37;
    font-weight: 500;
  }

  :deep(.diary-dialog .el-dialog__body) {
    background-color: #fdfbf7;
    padding: 20px;
    max-height: 600px;
    overflow-y: auto;
  }

  :deep(.diary-dialog .el-dialog__footer) {
    background-color: #f9f3e9;
    border-top: 1px solid #e8d8c3;
    padding: 15px 20px;
  }

  :deep(.diary-dialog .diary-content) {
    max-height: 300px;
    overflow-y: auto;
    background-color: #fff;
    padding: 12px;
    border-radius: 4px;
    border: 1px solid #e8d8c3;
  }

  :deep(.diary-dialog .diary-content img) {
    max-width: 100%;
    height: auto;
    border-radius: 4px;
  }

  /* 响应式设计 */
  @media screen and (max-width: 768px) {
    .diary-list-container {
      padding: 10px;
      gap: 10px;
    }
    
    .filter-header {
      flex-direction: column;
      align-items: stretch;
    }
    
    .search-section {
      width: 100%;
    }
    
    .add-btn {
      align-self: flex-start;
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
  
  @media screen and (max-width: 480px) {
    .diary-list-container {
      padding: 8px;
    }
    
    .calendar-header h2 {
      font-size: 18px;
    }
    
    .diary-meta {
      gap: 5px;
    }
    
    .diary-actions {
      flex-direction: column;
      align-items: flex-end;
    }
  }
  </style>