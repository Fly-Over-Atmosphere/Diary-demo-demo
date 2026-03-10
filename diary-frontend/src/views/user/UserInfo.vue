<template>
    <div class="user-info-container">
      <el-card>
        <template #header>
          <span>个人信息</span>
        </template>
  
        <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
          <el-form-item label="头像">
            <el-upload
              class="avatar-uploader"
              :show-file-list="false"
              :before-upload="beforeUpload"
              :http-request="handleUpload"
              accept="image/*"
            >
              <el-avatar :size="100" :src="form.userPic" />
              <div class="upload-tips">点击更换头像</div>
            </el-upload>
          </el-form-item>
  
          <el-form-item label="用户ID">
            <el-input v-model="form.id" disabled></el-input>
          </el-form-item>
  
          <el-form-item label="用户名" prop="username">
            <el-input v-model="form.username" disabled></el-input>
          </el-form-item>
  
          <el-form-item label="昵称" prop="nickname">
            <el-input v-model="form.nickname" placeholder="请输入昵称"></el-input>
          </el-form-item>
  
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="form.email" placeholder="请输入邮箱"></el-input>
          </el-form-item>
  
          <el-form-item label="创建时间">
            <el-input v-model="form.createTime" disabled></el-input>
          </el-form-item>
  
          <el-form-item>
            <el-button type="primary" @click="handleSubmit">修改信息</el-button>
            <el-button @click="resetForm">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </template>
  
  <script setup>
  import { ref, onMounted } from 'vue'
  import { ElMessage } from 'element-plus'
  import { useUserStore } from '@/store/user'
  import { updateUserInfoAPI, updateAvatarAPI } from '@/api/user'
  import { uploadFileAPI } from '@/api/upload'
  
  const userStore = useUserStore()
  const formRef = ref()
  
  // 表单数据
  const form = ref({
    id: undefined,
    username: '',
    nickname: '',
    email: '',
    userPic: '',
    createTime: ''
  })
  
  // 表单校验规则
  const rules = {
    nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
    email: [
      { required: true, message: '请输入邮箱', trigger: 'blur' },
      { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
    ]
  }
  
  // 上传前校验
  const beforeUpload = (file) => {
    const isImage = file.type.startsWith('image/')
    const isLt2M = file.size / 1024 / 1024 < 2
    if (!isImage) {
      ElMessage.error('只能上传图片文件！')
      return false
    }
    if (!isLt2M) {
      ElMessage.error('头像大小不能超过2MB！')
      return false
    }
    return true
  }
  
  // 处理头像上传
  const handleUpload = async (options) => {
    const { file } = options
    const res = await uploadFileAPI(file)
    // 更新头像
    await updateAvatarAPI(res.data)
    form.value.userPic = res.data
    userStore.userInfo.userPic = res.data
    ElMessage.success('头像更新成功')
  }
  
  // 提交修改
  const handleSubmit = async () => {
    await formRef.value.validate()
    await updateUserInfoAPI(form.value)
    ElMessage.success('个人信息更新成功')
    // 更新store里的用户信息
    userStore.setUserInfo(form.value)
  }
  
  // 重置表单
  const resetForm = () => {
    form.value = { ...userStore.userInfo }
  }
  
  // 页面加载
  onMounted(() => {
    form.value = { ...userStore.userInfo }
  })
  </script>
  
  <style scoped>
  .user-info-container {
    max-width: 600px;
    margin: 0 auto;
  }
  .avatar-uploader {
    text-align: center;
  }
  .upload-tips {
    font-size: 12px;
    color: #909399;
    margin-top: 8px;
  }
  </style>