<template>
  <div class="page">
    <h1 class="page-title">工具中心</h1>
    <el-form class="section" inline @submit.prevent="load">
      <el-form-item label="工具名称"><el-input v-model="query.name" clearable /></el-form-item>
      <el-form-item label="工具分类"><el-input v-model="query.type" clearable /></el-form-item>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </el-form>
    <div class="card-grid">
      <el-card v-for="item in records" :key="item.id" class="clickable" @click="$router.push(`/tools/${item.id}`)">
        <h2>{{ item.name }}</h2>
        <p class="muted">{{ item.type || '未分类' }} {{ item.version || '' }}</p>
        <p>{{ item.description || '暂无介绍' }}</p>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { apiGet, type PageResult } from '../api'

const query = reactive({ name: '', type: '' })
const records = ref<any[]>([])

async function load() {
  const page = await apiGet<PageResult<any>>('/tools', { ...query, page: 1, size: 50, status: 1 })
  records.value = page.records
}

function reset() {
  query.name = ''
  query.type = ''
  load()
}

onMounted(load)
</script>
