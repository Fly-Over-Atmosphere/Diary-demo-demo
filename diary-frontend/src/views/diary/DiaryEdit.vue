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
  
          <el-form-item label="日记封面" prop="coverImg">
            <el-upload
              class="cover-uploader"
              :show-file-list="false"
              :before-upload="beforeUpload"
              :http-request="handleUpload"
              accept="image/*"
            >
              <img v-if="form.coverImg" :src="form.coverImg" class="cover-image" />
              <el-icon v-else class="cover-uploader-icon"><Plus /></el-icon>
            </el-upload>
            <div class="tips">建议上传尺寸为800*450的图片，大小不超过10MB</div>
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
  import { ElMessage } from 'element-plus'
  // 适配diary.js的API引用
  import { addDiaryAPI, updateDiaryAPI, getDiaryDetailAPI } from '@/api/diary'
  import { getCategoryListAPI } from '@/api/category'
  import { uploadFileAPI } from '@/api/upload'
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
  
  // 表单数据（严格匹配接口文档3.1/3.2的请求参数）
  const form = ref({
    id: undefined,
    title: '',
    content: '',
    coverImg: '',
    state: '',
    categoryId: undefined
  })
  
  // 表单校验规则
  const rules = {
    title: [{ required: true, message: '请输入日记标题', trigger: 'blur' }],
    content: [{ required: true, message: '请输入日记正文', trigger: 'blur' }],
    coverImg: [{ required: true, message: '请上传日记封面', trigger: 'change' }],
    categoryId: [{ required: true, message: '请选择日记分类', trigger: 'change' }]
  }
  
  // 富文本编辑器配置
  const toolbarConfig = {}
  const editorConfig = {
    placeholder: '请记录今天的心情和故事...',
    MENU_CONF: {
      uploadImage: {
        async customUpload(file, insertFn) {
          const res = await uploadFileAPI(file)
          insertFn(res.data)
        }
      }
    }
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
  
  // 上传前校验（严格匹配接口文档4.1的文件要求）
  const beforeUpload = (file) => {
    const isImage = file.type.startsWith('image/')
    const isLt10M = file.size / 1024 / 1024 < 10
  
    if (!isImage) {
      ElMessage.error('只能上传图片文件！')
      return false
    }
    if (!isLt10M) {
      ElMessage.error('图片大小不能超过10MB！')
      return false
    }
    return true
  }
  
  // 处理封面上传
  const handleUpload = async (options) => {
    const { file } = options
    const res = await uploadFileAPI(file)
    form.value.coverImg = res.data
    ElMessage.success('封面上传成功')
  }
  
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
  
    if (isEdit.value) {
      // 编辑模式：更新日记（严格调用接口文档3.2的/article接口）
      await updateDiaryAPI(form.value)
      ElMessage.success('日记更新成功')
    } else {
      // 新增模式：发布日记（严格调用接口文档3.1的/article接口）
      await addDiaryAPI(form.value)
      ElMessage.success('日记发布成功')
    }
    // 跳转列表页
    router.push('/diary/list')
  }
  
  // 页面加载
  onMounted(() => {
    getCategoryList()
    if (isEdit.value) {
      getDiaryDetail()
    }
  })
  </script>
  
  <style scoped>
  .diary-edit-container {
    max-width: 1200px;
    margin: 0 auto;
  }
  .cover-uploader {
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    width: 400px;
    height: 225px;
    display: flex;
    align-items: center;
    justify-content: center;
  }
  .cover-uploader:hover {
    border-color: #409EFF;
  }
  .cover-uploader-icon {
    font-size: 28px;
    color: #8c939d;
  }
  .cover-image {
    width: 100%;
    height: 100%;
    object-fit: cover;
    display: block;
  }
  .tips {
    font-size: 12px;
    color: #909399;
    margin-top: 8px;
  }
  </style>