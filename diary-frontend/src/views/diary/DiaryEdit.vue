<template>
    <div class="diary-edit-container">
      <el-card>
        <template #header>
          <span>{{ isEdit ? '编辑日记' : '写日记' }}</span>
        </template>
  
        <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
          <el-form-item label="日记标题" prop="title">
            <el-input v-model="form.title" placeholder="请输入日记标题" maxlength="64" show-word-limit></el-input>
          </el-form-item>

          <el-form-item label="日记分类" prop="categoryId">
            <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 50%">
              <el-option
                v-for="item in categoryList"
                :key="item.id"
                :label="item.categoryName"
                :value="item.id"
              ></el-option>
            </el-select>
          </el-form-item>

          <el-form-item label="天气" prop="weather">
            <el-button-group>
              <el-button 
                v-for="weather in weatherOptions" 
                :key="weather.value"
                :type="form.weather === weather.value ? 'primary' : 'default'"
                @click="form.weather = weather.value"
              >
                {{ weather.label }}
              </el-button>
            </el-button-group>
          </el-form-item>

          <el-form-item label="心情" prop="mood">
            <el-button-group>
              <el-button 
                v-for="mood in moodOptions" 
                :key="mood.value"
                :type="form.mood === mood.value ? 'primary' : 'default'"
                @click="form.mood = mood.value"
              >
                {{ mood.label }}
              </el-button>
            </el-button-group>
          </el-form-item>


  
          <el-form-item label="日记正文" prop="content">
            <!-- 富文本编辑器 -->
            <div style="border: 1px solid #dcdfe6; border-radius: 4px">
              <Toolbar
                :editor="editorRef"
                :defaultConfig="toolbarConfig"
                mode="default"
                style="border-bottom: 1px solid #dcdfe6"
              />
              <Editor
                :defaultConfig="editorConfig"
                v-model="form.content"
                mode="default"
                style="height: 400px; overflow-y: hidden"
                @onCreated="handleCreated"
              />
            </div>
          </el-form-item>
  
          <el-form-item>
            <el-button type="primary" @click="handleSubmit('已发布')">发布日记</el-button>
            <el-button @click="handleSubmit('草稿')">存为草稿</el-button>
            <el-button @click="$router.back()">取消</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </template>
  
  <script setup>
  import { ref, onMounted, onBeforeUnmount } from 'vue'
  import { useRoute, useRouter } from 'vue-router'
  import { ElMessage, ElMessageBox } from 'element-plus'
  // 适配diary.js的API引用
  import { addDiaryAPI, updateDiaryAPI, getDiaryDetailAPI, getDiaryListAPI } from '@/api/diary'
  import { getCategoryListAPI } from '@/api/category'
  // 富文本编辑器
  import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
  import '@wangeditor/editor/dist/css/style.css'
  
  const route = useRoute()
  const router = useRouter()
  const formRef = ref()
  
  // 是否编辑模式
  const isEdit = ref(!!route.params.id)
  // 分类列表
  const categoryList = ref([])
  // 编辑器实例
  const editorRef = ref()
  
  // 天气选项（带表情符号）
  const weatherOptions = ref([
    { label: '☀️ 晴天', value: 'sunny' },
    { label: '⛅ 多云', value: 'cloudy' },
    { label: '🌧️ 雨天', value: 'rainy' },
    { label: '❄️ 雪天', value: 'snowy' },
    { label: '☁️ 阴天', value: 'overcast' }
  ])

  // 心情选项（带表情符号）
  const moodOptions = ref([
    { label: '😊 开心', value: 'happy' },
    { label: '😢 难过', value: 'sad' },
    { label: '😌 平静', value: 'calm' },
    { label: '😠 愤怒', value: 'angry' },
    { label: '😰 焦虑', value: 'anxious' }
  ])

  // 表单数据（严格匹配接口文档3.1/3.2的请求参数）
  const form = ref({
    id: undefined,
    title: '',
    content: '',
    state: '',
    categoryId: undefined,
    weather: '',
    mood: ''
  })
  
  // 表单校验规则
  const rules = {
    title: [{ required: true, message: '请输入日记标题', trigger: 'blur' }],
    content: [{ required: true, message: '请输入日记正文', trigger: 'blur' }],
    categoryId: [{ required: true, message: '请选择日记分类', trigger: 'change' }],
    weather: [{ required: true, message: '请选择天气', trigger: 'change' }],
    mood: [{ required: true, message: '请选择心情', trigger: 'change' }]
  }
  
  // 富文本编辑器配置
  const toolbarConfig = {}
  const editorConfig = {
    placeholder: '请记录今天的心情和故事...'
  }
  
  // 编辑器创建时保存实例
  const handleCreated = (editor) => {
    editorRef.value = editor
  }
  
  // 页面销毁前销毁编辑器，防止内存泄漏
  onBeforeUnmount(() => {
    const editor = editorRef.value
    if (editor == null) return
    editor.destroy()
  })
  
  // 获取分类列表
  const getCategoryList = async () => {
    const res = await getCategoryListAPI()
    categoryList.value = res.data
  }
  
  // 获取日记详情（编辑模式，严格调用接口文档3.3的/article/detail接口）
  const getDiaryDetail = async () => {
    const res = await getDiaryDetailAPI(route.params.id)
    form.value = res.data
  }
  
  // 提交表单
  const handleSubmit = async (state) => {
    form.value.state = state
    await formRef.value.validate()

    if (!isEdit.value) {
      // 检查是否已经存在同日期同分类的日记
      const today = new Date()
      const dateStr = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`
      
      // 获取所有日记
      const res = await getDiaryListAPI({ pageNum: 1, pageSize: 1000 })
      const existingDiary = res.data.items.find(diary => {
        const diaryDate = new Date(diary.createTime)
        const diaryDateStr = `${diaryDate.getFullYear()}-${String(diaryDate.getMonth() + 1).padStart(2, '0')}-${String(diaryDate.getDate()).padStart(2, '0')}`
        return diaryDateStr === dateStr && diary.categoryId === form.value.categoryId
      })
      
      if (existingDiary) {
        ElMessageBox.confirm('今天该分类下已经有一篇日记了，是否覆盖？', '提示', {
          confirmButtonText: '覆盖',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(async () => {
          // 覆盖现有日记
          form.value.id = existingDiary.id
          await updateDiaryAPI(form.value)
          ElMessage.success('日记更新成功')
          router.push('/diary/list')
        }).catch(() => {})
        return
      }
    }

    if (isEdit.value) {
      // 编辑模式：更新日记
      await updateDiaryAPI(form.value)
      ElMessage.success('日记更新成功')
    } else {
      // 新增模式：发布日记
      await addDiaryAPI(form.value)
      ElMessage.success('日记发布成功')
    }
    // 跳转列表页
    router.push('/diary/list')
  }
  
  // 页面加载
  onMounted(async () => {
    await getCategoryList()
    if (isEdit.value) {
      getDiaryDetail()
    } else {
      // 自动填充标题为当前日期
      const today = new Date()
      const year = today.getFullYear()
      const month = String(today.getMonth() + 1).padStart(2, '0')
      const day = String(today.getDate()).padStart(2, '0')
      form.value.title = `${year}-${month}-${day}`
      
      // 默认选择"日记"分类
      const diaryCategory = categoryList.value.find(item => item.categoryName === '日记')
      if (diaryCategory) {
        form.value.categoryId = diaryCategory.id
      }
    }
  })
  </script>
  
  <style scoped>
  .diary-edit-container {
    width: 100%;
    margin: 0 auto;
    padding: 15px;
  }
  
  .el-card {
    background-color: #f9f3e9;
    border: 1px solid #e8d8c3;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
    position: relative;
  }
  
  .el-card::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background-image: repeating-linear-gradient(
      transparent,
      transparent 28px,
      #e8d8c3 28px,
      #e8d8c3 29px
    );
    pointer-events: none;
    z-index: 0;
  }
  
  .el-form {
    position: relative;
    z-index: 1;
  }
  
  .el-button-group {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
  }
  
  .el-button {
    margin-bottom: 8px;
  }
  
  /* 响应式设计 */
  @media screen and (max-width: 768px) {
    .diary-edit-container {
      padding: 10px;
    }
    
    .el-form-item {
      margin-bottom: 15px;
    }
    
    .el-form-item__label {
      font-size: 14px;
    }
    
    .el-button-group {
      gap: 5px;
    }
    
    .el-button {
      font-size: 12px;
      padding: 8px 12px;
    }
  }
  
  @media screen and (max-width: 480px) {
    .diary-edit-container {
      padding: 8px;
    }
    
    .el-form-item__label {
      width: 80px !important;
      font-size: 12px;
    }
    
    .el-form-item__content {
      margin-left: 90px !important;
    }
    
    .el-select {
      width: 100% !important;
    }
    
    :deep(.w-e-text-container) {
      height: 250px !important;
    }
  }
  </style>