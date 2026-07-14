<template>
  <div class="page">
    <h1 class="page-title">标准中心</h1>
    <el-form class="section" inline @submit.prevent="load">
      <el-form-item label="依据名称"><el-input v-model="query.name" clearable /></el-form-item>
      <el-form-item label="类型"><el-input v-model="query.type" clearable /></el-form-item>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </el-form>
    <el-table :data="records" class="section">
      <el-table-column prop="name" label="依据名称" />
      <el-table-column prop="type" label="类型" width="160" />
      <el-table-column prop="code" label="编号" width="180" />
      <el-table-column label="操作" width="100">
        <template #default="{ row }"><el-button link type="primary" @click="$router.push(`/references/${row.id}`)">查看</el-button></template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { apiGet, type PageResult } from '../api'

const query = reactive({ name: '', type: '' })
const records = ref<any[]>([])

async function load() {
  const page = await apiGet<PageResult<any>>('/references', { ...query, page: 1, size: 50, status: 1 })
  records.value = page.records
}

function reset() {
  query.name = ''
  query.type = ''
  load()
}

onMounted(load)
</script>
