<template>
  <div class="page business-page">
    <div class="business-heading">
      <div>
        <h1 class="page-title">业务中心</h1>
        <p>围绕公司核心测试服务，统一展示业务方向、测试项目、检测依据与工具资源。</p>
      </div>
      <el-tag type="primary" effect="plain">{{ records.length }} 个业务方向</el-tag>
    </div>

    <div class="business-grid">
      <article
        v-for="(item, index) in records"
        :key="item.id"
        class="business-card"
        @click="$router.push(`/business/${item.id}`)"
      >
        <div class="business-card-top">
          <span class="business-index">{{ String(index + 1).padStart(2, '0') }}</span>
          <el-tag size="small" type="success" effect="plain">启用</el-tag>
        </div>
        <h2>{{ item.name }}</h2>
        <p>{{ item.description || '暂无介绍' }}</p>
        <div class="business-card-footer">
          <span>测试项目</span>
          <el-button link type="primary">查看详情</el-button>
        </div>
      </article>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { apiGet, type PageResult } from '../api'

interface Business {
  id: string
  name: string
  description?: string
}

const records = ref<Business[]>([])

onMounted(async () => {
  const page = await apiGet<PageResult<Business>>('/business', { page: 1, size: 50, status: 1 })
  records.value = page.records
})
</script>

<style scoped>
.business-page {
  max-width: 1160px;
}

.business-heading {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 20px;
}

.business-heading p {
  margin: 0;
  color: #606266;
  line-height: 1.7;
}

.business-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(320px, 1fr));
  gap: 18px;
}

.business-card {
  min-height: 230px;
  display: flex;
  flex-direction: column;
  padding: 24px;
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  cursor: pointer;
  transition: border-color 0.2s ease, box-shadow 0.2s ease, transform 0.2s ease;
}

.business-card:hover {
  border-color: #1677ff;
  box-shadow: 0 10px 28px rgba(22, 119, 255, 0.12);
  transform: translateY(-2px);
}

.business-card-top,
.business-card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.business-index {
  color: #a8abb2;
  font-size: 18px;
  font-weight: 700;
}

.business-card h2 {
  margin: 22px 0 12px;
  font-size: 24px;
  line-height: 1.3;
}

.business-card p {
  flex: 1;
  margin: 0;
  color: #606266;
  line-height: 1.8;
  display: -webkit-box;
  overflow: hidden;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
}

.business-card-footer {
  margin-top: 22px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
  color: #909399;
}
</style>
