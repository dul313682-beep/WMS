<template>
  <div class="login-page">
    <div class="login-card">
      <h1 class="login-title">仓库管理系统</h1>
      <p class="login-subtitle">Vue3 + Spring Boot 前后端分离演示项目</p>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" @keyup.enter="handleLogin" />
        </el-form-item>
        <el-button type="primary" color="#4CAF50" style="width: 100%" @click="handleLogin">登录</el-button>
        <div style="margin-top: 14px; color: #666; font-size: 13px;">默认账号：admin / 123456</div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../utils/request'

const router = useRouter()
const formRef = ref()

const form = reactive({
  username: 'admin',
  password: '123456'
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  await formRef.value.validate()
  const res = await request.post('/auth/login', form)
  localStorage.setItem('token', res.data.token)
  localStorage.setItem('userInfo', JSON.stringify(res.data.userInfo))
  ElMessage.success('登录成功')
  router.push('/dashboard')
}
</script>
