<template>
  <div class="page">
    <h1 class="page-title">{{ detail?.reference?.name || '标准详情' }}</h1>
    <section class="section"><h2 class="section-title">标准介绍</h2><p>{{ detail?.reference?.description || '暂无介绍' }}</p></section>
    <section class="section"><h2 class="section-title">标准内容</h2><p>{{ detail?.reference?.content || '暂无内容' }}</p></section>
    <section class="section">
      <h2 class="section-title">关联业务</h2>
      <el-table :data="detail?.testItems || []">
        <el-table-column prop="name" label="测试项目" />
        <el-table-column label="操作" width="100"><template #default="{ row }"><el-button link type="primary" @click="$router.push(`/test-items/${row.id}`)">查看</el-button></template></el-table-column>
      </el-table>
    </section>
    <section class="section">
      <h2 class="section-title">关联工具</h2>
      <el-table :data="detail?.tools || []">
        <el-table-column prop="name" label="工具名称" />
        <el-table-column label="操作" width="100"><template #default="{ row }"><el-button link type="primary" @click="$router.push(`/tools/${row.id}`)">查看</el-button></template></el-table-column>
      </el-table>
    </section>
    <section class="section">
      <h2 class="section-title">资料下载</h2>
      <el-table :data="detail?.attachments || []" empty-text="暂无资料">
        <el-table-column prop="fileName" label="文件名" />
        <el-table-column label="大小" width="120">
          <template #default="{ row }">{{ formatSize(row.fileSize) }}</template>
        </el-table-column>
        <el-table-column label="下载" width="100">
          <template #default="{ row }">
            <el-link type="primary" :href="attachmentUrl(row.id)" target="_blank">下载</el-link>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { apiGet, attachmentUrl } from '../api'

const route = useRoute()
const detail = ref<any>(null)
onMounted(async () => { detail.value = await apiGet(`/references/${route.params.id}`) })

function formatSize(size: number) {
  if (!size) return '-'
  if (size < 1024) return `${size} B`
  if (size < 1024 * 1024) return `${(size / 1024).toFixed(1)} KB`
  return `${(size / 1024 / 1024).toFixed(1)} MB`
}
</script>
