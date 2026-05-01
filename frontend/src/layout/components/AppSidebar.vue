<template>
  <div class="sidebar-wrapper">
    <div class="sidebar-logo">WMS 管理后台</div>
    <el-menu
      router
      :default-active="route.path"
      background-color="#2E7D32"
      text-color="#ffffff"
      active-text-color="#ffffff"
      class="sidebar-menu"
    >
      <el-menu-item v-for="item in menuList" :key="item.path" :index="item.path">
        <el-icon><component :is="item.meta.icon" /></el-icon>
        <span>{{ item.meta.title }}</span>
      </el-menu-item>
    </el-menu>
  </div>
</template>

<script setup>
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const menuList = router.options.routes.find((item) => item.path === '/')?.children || []
</script>
