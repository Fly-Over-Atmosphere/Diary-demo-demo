<template>
    <div class="pwd-container">
      <el-card>
        <template #header>
          <span>修改密码</span>
        </template>
  
        <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
          <el-form-item label="原密码" prop="old_pwd">
            <el-input v-model="form.old_pwd" type="password" placeholder="请输入原密码" show-password></el-input>
          </el-form-item>
          <el-form-item label="新密码" prop="new_pwd">
            <el-input v-model="form.new_pwd" type="password" placeholder="请输入新密码" show-password></el-input>
          </el-form-item>
          <el-form-item label="确认新密码" prop="re_pwd">
            <el-input v-model="form.re_pwd" type="password" placeholder="请再次输入新密码" show-password></el-input>
          </el-form-item>
  
          <el-form-item>
            <el-button type="primary" @click="handleSubmit">确认修改</el-button>
            <el-button @click="resetForm">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </template>
  
  <script setup>
  import { ref, reactive } from 'vue'
  import { useRouter } from 'vue-router'
  import { ElMessageBox, ElMessage } from 'element-plus'
  import { updatePwdAPI } from '@/api/user'
  import { useUserStore } from '@/store/user'
  
  const router = useRouter()
  const userStore = useUserStore()
  const formRef = ref()
  
  // 表单数据（严格匹配接口文档参数）
  const form = ref({
    old_pwd: '',
    new_pwd: '',
    re_pwd: ''
  })
  
  // 自定义校验：两次密码一致
  const validateRePwd = (rule, value, callback) => {
    if (value !== form.value.new_pwd) {
      callback(new Error('两次输入的新密码不一致'))
    } else {
      callback()
    }
  }
  
  // 自定义校验：新密码不能和原密码一样
  const validateNewPwd = (rule, value, callback) => {
    if (value === form.value.old_pwd) {
      callback(new Error('新密码不能和原密码一致'))
    } else {
      callback()
    }
  }
  
  // 表单校验规则
  const rules = reactive({
    old_pwd: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
    new_pwd: [
      { required: true, message: '请输入新密码', trigger: 'blur' },
      { min: 5, max: 16, message: '密码长度为5-16位', trigger: 'blur' },
      { validator: validateNewPwd, trigger: 'blur' }
    ],
    re_pwd: [
      { required: true, message: '请再次输入新密码', trigger: 'blur' },
      { validator: validateRePwd, trigger: 'blur' }
    ]
  })
  
  // 提交修改
  const handleSubmit = async () => {
    await formRef.value.validate()
    ElMessageBox.confirm('确定要修改密码吗？修改后需要重新登录！', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(async () => {
      await updatePwdAPI(form.value)
      ElMessage.success('密码修改成功，请重新登录')
      // 清空用户信息，跳转登录
      userStore.clearUserInfo()
      router.replace('/login')
    }).catch(() => {})
  }
  
  // 重置表单
  const resetForm = () => {
    formRef.value.resetFields()
  }
  </script>
  
  <style scoped>
  .pwd-container {
    max-width: 500px;
    margin: 0 auto;
  }
  </style>