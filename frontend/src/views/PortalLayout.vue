<template>
  <el-container class="portal">
    <el-header class="portal-header">
      <div class="brand">中科卓信测试服务平台</div>
      <el-menu mode="horizontal" router :default-active="$route.path" class="nav">
        <el-menu-item index="/business">业务</el-menu-item>
        <el-menu-item index="/tools">工具中心</el-menu-item>
        <el-menu-item index="/references">标准中心</el-menu-item>
      </el-menu>
      <el-button v-if="auth.user?.role === 'admin'" @click="$router.push('/admin')">后台管理</el-button>
      <el-button @click="logout">退出</el-button>
    </el-header>
    <el-main>
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()

function logout() {
  auth.logout()
  router.push('/login')
}
</script>

<style scoped>
.portal-header {
  display: flex;
  align-items: center;
  gap: 16px;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
}

.brand {
  font-size: 18px;
  font-weight: 600;
  white-space: nowrap;
}

.nav {
  flex: 1;
}
</style>
