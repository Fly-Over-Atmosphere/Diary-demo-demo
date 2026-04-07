<template>
    <div class="register-container">
      <el-card class="register-card">
        <h2 class="title">用户注册</h2>
        <el-form :model="form" :rules="rules" ref="formRef" label-width="80px" size="large">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="form.username" placeholder="请输入用户名" clearable></el-input>
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password clearable></el-input>
          </el-form-item>
          <el-form-item label="确认密码" prop="rePassword">
            <el-input v-model="form.rePassword" type="password" placeholder="请再次输入密码" show-password clearable></el-input>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleRegister" class="submit-btn">注册</el-button>
          </el-form-item>
          <div class="tips">
            已有账号？<router-link to="/login">立即登录</router-link>
          </div>
        </el-form>
      </el-card>
    </div>
  </template>
  
  <script setup>
  import { ref } from 'vue'
  import { useRouter } from 'vue-router'
  import { ElMessage } from 'element-plus'
  import { registerAPI } from '@/api/user'
  
  const router = useRouter()
  const formRef = ref()
  
  // 表单数据
  const form = ref({
    username: '',
    password: '',
    rePassword: ''
  })
  
  // 自定义校验：两次密码一致
  const validateRePassword = (rule, value, callback) => {
    if (value !== form.value.password) {
      callback(new Error('两次输入的密码不一致'))
    } else {
      callback()
    }
  }
  
  // 表单校验规则
  const rules = {
    username: [
      { required: true, message: '请输入用户名', trigger: 'blur' },
      { min: 5, max: 16, message: '用户名长度为5-16位', trigger: 'blur' }
    ],
    password: [
      { required: true, message: '请输入密码', trigger: 'blur' },
      { min: 5, max: 16, message: '密码长度为5-16位', trigger: 'blur' }
    ],
    rePassword: [
      { required: true, message: '请再次输入密码', trigger: 'blur' },
      { validator: validateRePassword, trigger: 'blur' }
    ]
  }
  
  // 注册方法
  const handleRegister = async () => {
    await formRef.value.validate()
    // 调用注册接口，只传username和password，匹配接口文档
    await registerAPI({
      username: form.value.username,
      password: form.value.password
    })
    ElMessage.success('注册成功，请登录')
    router.replace('/login')
  }
  </script>
  
  <style scoped>
/* 注册页面容器 */
.register-container {
  width: 100vw;
  height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 20px;
  position: relative;
  z-index: 1;
}

/* 覆盖全局body样式 */
.register-container::before {
  content: '';
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  z-index: -1;
}

/* 注册卡片 */
.register-card {
  width: 100%;
  max-width: 420px;
  border-radius: 12px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
  background-color: #ffffff !important;
  border: 1px solid #e6e6e6 !important;
}

/* 标题 */
.title {
  text-align: center;
  margin-bottom: 20px;
  color: #303133 !important;
  font-size: 24px;
  font-weight: 600;
}

/* 提交按钮 */
.submit-btn {
  width: 100%;
  background-color: #409EFF !important;
  border-color: #409EFF !important;
}

/* 提示文字 */
.tips {
  text-align: center;
  color: #909399 !important;
  font-size: 14px;
  margin-top: 10px;
}

/* 输入框样式 */
.register-card :deep(.el-input__inner) {
  background-color: #ffffff !important;
  border-color: #dcdfe6 !important;
  color: #303133 !important;
}

/* 表单标签 */
.register-card :deep(.el-form-item__label) {
  color: #303133 !important;
}

/* 移除过渡效果 */
.register-container,
.register-container * {
  transition: none !important;
}

/* 响应式设计 */
@media screen and (max-width: 480px) {
  .register-container {
    padding: 0 15px;
  }
  
  .title {
    font-size: 20px;
    margin-bottom: 15px;
  }
}
</style>