<template>
  <header class="app-header">
    <div class="app-header__title">仓库管理系统</div>
    <div class="app-header__right">
      <span class="app-header__user">{{ userInfo.realName || userInfo.username }}（{{ roleText }}）</span>
      <el-button color="#E53935" plain @click="handleLogout">退出登录</el-button>
    </div>
  </header>
</template>

<script setup>
import { computed } from 'vue'
import { ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'

const router = useRouter()
const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')

const roleText = computed(() => (userInfo.role === 'admin' ? '管理员' : '员工'))

const handleLogout = async () => {
  await ElMessageBox.confirm('确认退出当前账号吗？', '提示', {
    type: 'warning'
  })
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
  router.push('/login')
}
</script>
