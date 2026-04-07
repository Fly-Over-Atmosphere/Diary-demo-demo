<template>
  <div class="user-info-container">
    <el-card>
      <template #header>
        <span>个人信息</span>
      </template>

      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="头像">
          <div class="avatar-upload">
            <div class="avatar-preview">
              <img :src="form.userPic" alt="用户头像" class="avatar-img">
            </div>
            <input
              type="file"
              ref="fileInput"
              accept="image/*"
              @change="handleFileChange"
              style="display: none;"
            >
            <el-button @click="$refs.fileInput.click()">更换头像</el-button>
          </div>
        </el-form-item>

        <!-- 主题切换 -->
        <ThemeSwitch />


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
import ThemeSwitch from '@/components/ThemeSwitch.vue'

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

// 处理文件选择
const handleFileChange = async (event) => {
  const file = event.target.files[0]
  if (!file) return

  // 1. 前端预览
  const reader = new FileReader()
  reader.onload = (e) => {
    form.value.userPic = e.target.result
  }
  reader.readAsDataURL(file)

  // 2. 上传到后端
  try {
    const res = await uploadFileAPI(file)
    if (res.code === 0) {
      // 更新数据库中的头像地址
      await updateAvatarAPI(res.data)
      // 更新store中的头像地址
      form.value.userPic = res.data
      userStore.userInfo.userPic = res.data
      ElMessage.success('头像更新成功')
    } else {
      ElMessage.error(res.message || '上传失败')
      // 恢复原来的头像
      form.value.userPic = userStore.userInfo.userPic
    }
  } catch (err) {
    console.error('上传失败', err)
    ElMessage.error('头像上传失败，请重试')
    // 恢复原来的头像
    form.value.userPic = userStore.userInfo.userPic
  }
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
.avatar-upload {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.avatar-preview {
  margin-bottom: 10px;
}
.avatar-img {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  object-fit: cover;
}
.upload-tips {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}
</style>