<template>
    <div class="login-container">
      <el-card class="login-card">
        <h2 class="title">在线日记本</h2>
        <el-form :model="form" :rules="rules" ref="formRef" label-width="80px" size="large">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="form.username" placeholder="请输入用户名" clearable></el-input>
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password clearable></el-input>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleLogin" class="submit-btn">登录</el-button>
          </el-form-item>
          <div class="tips">
            还没有账号？<router-link to="/register">立即注册</router-link>
          </div>
        </el-form>
      </el-card>
    </div>
  </template>
  
  <script setup>
  import { ref } from 'vue'
  import { useRouter } from 'vue-router'
  import { ElMessage } from 'element-plus'
  import { loginAPI, getUserInfoAPI } from '@/api/user'
  import { useUserStore } from '@/store/user'
  
  const router = useRouter()
  const userStore = useUserStore()
  const formRef = ref()
  
  // 表单数据
  const form = ref({
    username: '',
    password: ''
  })
  
  // 表单校验规则（严格匹配接口文档要求）
  const rules = {
    username: [
      { required: true, message: '请输入用户名', trigger: 'blur' },
      { min: 5, max: 16, message: '用户名长度为5-16位', trigger: 'blur' }
    ],
    password: [
      { required: true, message: '请输入密码', trigger: 'blur' },
      { min: 5, max: 16, message: '密码长度为5-16位', trigger: 'blur' }
    ]
  }
  
  // 登录方法
  const handleLogin = async () => {
    // 表单校验
    await formRef.value.validate()
    // 调用登录接口
    const res = await loginAPI(form.value)
    // 存储Token
    userStore.setToken(res.data)
    // 获取并存储用户信息
    const userInfoRes = await getUserInfoAPI()
    userStore.setUserInfo(userInfoRes.data)
    // 提示成功，跳转首页
    ElMessage.success('登录成功')
    router.replace('/')
  }
  </script>
  
  <style scoped>
  .login-container {
    width: 100vw;
    height: 100vh;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    display: flex;
    align-items: center;
    justify-content: center;
  }
  .login-card {
    width: 420px;
    border-radius: 12px;
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
  }
  .title {
    text-align: center;
    margin-bottom: 30px;
    color: #303133;
    font-size: 28px;
    font-weight: 600;
  }
  .submit-btn {
    width: 100%;
  }
  .tips {
    text-align: center;
    color: #909399;
    font-size: 14px;
    margin-top: 10px;
  }
  </style>