<template>
  <el-container class="admin">
    <el-aside width="220px">
      <div class="admin-brand">后台管理</div>
      <el-menu router :default-active="$route.path">
        <el-menu-item index="/admin/business">一级业务</el-menu-item>
        <el-menu-item index="/admin/test-items">测试项目</el-menu-item>
        <el-menu-item index="/admin/references">检测依据</el-menu-item>
        <el-menu-item index="/admin/tools">工具管理</el-menu-item>
        <el-menu-item index="/admin/users">用户管理</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="admin-header">
        <el-button @click="$router.push('/business')">返回前台</el-button>
        <el-button @click="logout">退出</el-button>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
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
.admin {
  min-height: 100vh;
}

.admin :deep(.el-aside) {
  min-height: 100vh;
  background: #fff;
  border-right: 1px solid #ebeef5;
}

.admin-brand {
  height: 60px;
  display: grid;
  place-items: center;
  font-size: 18px;
  font-weight: 600;
  background: #fff;
}

.admin :deep(.el-menu) {
  min-height: calc(100vh - 60px);
  border-right: 0;
}

.admin-header {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 12px;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
}
</style>
