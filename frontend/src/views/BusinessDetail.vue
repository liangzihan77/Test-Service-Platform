<template>
  <div class="page">
    <h1 class="page-title">{{ business?.name || '一级业务' }}</h1>
    <section class="section">
      <h2 class="section-title">业务介绍</h2>
      <p>{{ business?.description || '暂无介绍' }}</p>
    </section>
    <section class="section">
      <h2 class="section-title">测试项目</h2>
      <div class="card-grid">
        <el-card v-for="item in testItems" :key="item.id" class="clickable" @click="$router.push(`/test-items/${item.id}`)">
          <h3>{{ item.name }}</h3>
          <p class="muted">{{ item.description || '暂无介绍' }}</p>
        </el-card>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { apiGet, type PageResult } from '../api'

const route = useRoute()
const business = ref<any>(null)
const testItems = ref<any[]>([])

onMounted(async () => {
  const id = String(route.params.id)
  business.value = await apiGet(`/business/${id}`)
  const page = await apiGet<PageResult<any>>('/test-items', { businessId: id, page: 1, size: 100, status: 1 })
  testItems.value = page.records
})
</script>
