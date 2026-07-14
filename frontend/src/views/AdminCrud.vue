<template>
  <div class="page admin-page">
    <h1 class="page-title">{{ config.title }}</h1>

    <el-form class="section query-bar" inline @submit.prevent="load">
      <el-form-item v-for="field in config.search" :key="field.key" :label="field.label">
        <el-select v-if="field.type === 'select'" v-model="query[field.key]" clearable>
          <el-option v-for="option in field.options" :key="option.value" :label="option.label" :value="option.value" />
        </el-select>
        <el-input v-else v-model="query[field.key]" clearable />
      </el-form-item>
      <div class="query-actions">
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="reset">重置</el-button>
        <el-button @click="load">刷新</el-button>
        <el-button type="primary" @click="openCreate">新增</el-button>
      </div>
    </el-form>

    <el-table :data="records" class="section admin-table">
      <el-table-column
        v-for="field in config.columns"
        :key="field.key"
        :label="field.label"
        :min-width="columnWidth(field.key)"
        :show-overflow-tooltip="isOverflowColumn(field.key)"
      >
        <template #default="{ row }">
          <el-tag v-if="field.key === 'status'" :type="row.status === 1 ? 'success' : 'info'">
            {{ row.status === 1 ? '启用' : '停用' }}
          </el-tag>
          <span v-else-if="field.key === 'businessId'">{{ businessName(row.businessId) }}</span>
          <span v-else-if="field.key === 'role'">{{ row.role === 'admin' ? '管理员' : '普通用户' }}</span>
          <span v-else class="admin-cell-text" :class="{ 'is-long': isLongTextColumn(field.key) }">
            {{ row[field.key] || '-' }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button v-if="kind === 'users'" link type="warning" @click="resetPassword(row)">重置密码</el-button>
          <el-popconfirm title="是否确认删除？" @confirm="remove(row)">
            <template #reference>
              <el-button link type="danger">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      background
      layout="total, prev, pager, next"
      :total="total"
      :page-size="page.size"
      :current-page="page.page"
      @current-change="(value: number) => { page.page = value; load() }"
    />

    <el-drawer v-model="drawerVisible" :title="editingId ? '编辑' : '新增'" :size="drawerSize" destroy-on-close>
      <el-tabs v-model="activeTab">
        <el-tab-pane label="基本信息" name="base">
          <el-form :model="form" label-width="110px">
            <el-form-item v-for="field in config.fields" :key="field.key" :label="field.label">
              <el-input
                v-if="field.type === 'textarea'"
                v-model="form[field.key]"
                type="textarea"
                :rows="5"
              />
              <el-select v-else-if="field.type === 'select'" v-model="form[field.key]" clearable filterable>
                <el-option v-for="option in field.options" :key="option.value" :label="option.label" :value="option.value" />
              </el-select>
              <el-input-number v-else-if="field.type === 'number'" v-model="form[field.key]" :min="0" />
              <el-date-picker v-else-if="field.type === 'date'" v-model="form[field.key]" value-format="YYYY-MM-DD" />
              <el-input v-else v-model="form[field.key]" :type="field.type === 'password' ? 'password' : 'text'" show-password />
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane v-if="kind === 'test-items'" label="检测依据" name="references">
          <relation-picker
            v-model="relations.referenceIds"
            :options="references"
            label-key="name"
            value-key="id"
            placeholder="添加检测依据"
          />
        </el-tab-pane>

        <el-tab-pane v-if="kind === 'test-items'" label="检测工具" name="tools">
          <relation-picker
            v-model="relations.toolIds"
            :options="tools"
            label-key="name"
            value-key="id"
            placeholder="添加工具"
          />
        </el-tab-pane>

        <el-tab-pane v-if="kind === 'references'" label="关联测试项目" name="testItems">
          <relation-picker
            v-model="relations.testItemIds"
            :options="testItems"
            label-key="name"
            value-key="id"
            placeholder="添加测试项目"
          />
        </el-tab-pane>

        <el-tab-pane v-if="kind === 'tools'" label="关联测试项目" name="testItems">
          <relation-picker
            v-model="relations.testItemIds"
            :options="testItems"
            label-key="name"
            value-key="id"
            placeholder="添加测试项目"
          />
        </el-tab-pane>

        <el-tab-pane v-if="kind === 'tools'" label="关联检测依据" name="references">
          <relation-picker
            v-model="relations.referenceIds"
            :options="references"
            label-key="name"
            value-key="id"
            placeholder="添加检测依据"
          />
        </el-tab-pane>

        <el-tab-pane v-if="supportsAttachments" label="资料管理" name="attachments">
          <el-alert v-if="!editingId" title="请先保存基础信息，再上传附件。" type="info" show-icon :closable="false" />
          <template v-else>
            <el-upload :http-request="uploadAttachment" :show-file-list="false">
              <el-button type="primary">上传附件</el-button>
            </el-upload>
            <el-table :data="attachments" class="attachment-table">
              <el-table-column prop="fileName" label="文件名称" />
              <el-table-column label="大小" width="120">
                <template #default="{ row }">{{ formatSize(row.fileSize) }}</template>
              </el-table-column>
              <el-table-column prop="createdAt" label="上传时间" width="180" />
              <el-table-column label="操作" width="140">
                <template #default="{ row }">
                  <el-link type="primary" :href="attachmentUrl(row.id)" target="_blank">下载</el-link>
                  <el-button link type="danger" @click="deleteAttachment(row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </template>
        </el-tab-pane>
      </el-tabs>

      <template #footer>
        <el-button @click="drawerVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { computed, defineComponent, h, onMounted, reactive, ref, resolveComponent, watch, type PropType } from 'vue'
import { ElMessage } from 'element-plus'
import { apiDelete, apiGet, apiPost, apiPut, apiUpload, attachmentUrl, type PageResult } from '../api'

type Kind = 'business' | 'test-items' | 'references' | 'tools' | 'users'
type Id = string | number
type Option = { label: string; value: string | number }
type Field = { key: string; label: string; type?: 'text' | 'textarea' | 'number' | 'select' | 'date' | 'password'; options?: Option[] }

const RelationPicker = defineComponent({
  props: {
    modelValue: { type: Array as PropType<Id[]>, required: true },
    options: { type: Array as PropType<any[]>, required: true },
    labelKey: { type: String, required: true },
    valueKey: { type: String, required: true },
    placeholder: { type: String, required: true }
  },
  emits: ['update:modelValue'],
  setup(props, { emit }) {
    const ElSelect = resolveComponent('el-select')
    const ElOption = resolveComponent('el-option')
    return () => h('div', { class: 'relation-picker' }, [
      h(ElSelect, {
        modelValue: props.modelValue,
        'onUpdate:modelValue': (value: Id[]) => emit('update:modelValue', value),
        multiple: true,
        filterable: true,
        clearable: true,
        placeholder: props.placeholder
      }, () => props.options.map((item: any) => h(ElOption, {
        key: item[props.valueKey],
        label: item[props.labelKey],
        value: item[props.valueKey]
      })))
    ])
  }
})

const props = defineProps<{ kind: Kind }>()
const statusOptions = [{ label: '启用', value: 1 }, { label: '停用', value: 0 }]
const roleOptions = [{ label: '管理员', value: 'admin' }, { label: '普通用户', value: 'user' }]
const referenceTypes = ['法律法规', '国家标准', '行业标准', '企业标准', '项目依据'].map((value) => ({ label: value, value }))
const configs: Record<Kind, { title: string; url: string; search: Field[]; columns: Field[]; fields: Field[] }> = {
  business: {
    title: '一级业务管理',
    url: '/business',
    search: [{ key: 'name', label: '业务名称' }, { key: 'status', label: '状态', type: 'select', options: statusOptions }],
    columns: [{ key: 'name', label: '业务名称' }, { key: 'description', label: '业务介绍' }, { key: 'sortOrder', label: '排序' }, { key: 'status', label: '状态' }, { key: 'updatedAt', label: '更新时间' }],
    fields: [{ key: 'name', label: '业务名称' }, { key: 'description', label: '业务介绍', type: 'textarea' }, { key: 'sortOrder', label: '排序', type: 'number' }, { key: 'status', label: '状态', type: 'select', options: statusOptions }]
  },
  'test-items': {
    title: '测试项目管理',
    url: '/test-items',
    search: [{ key: 'businessId', label: '所属业务' }, { key: 'name', label: '项目名称' }, { key: 'status', label: '状态', type: 'select', options: statusOptions }],
    columns: [{ key: 'name', label: '项目名称' }, { key: 'businessId', label: '所属业务' }, { key: 'sortOrder', label: '排序' }, { key: 'status', label: '状态' }, { key: 'updatedAt', label: '更新时间' }],
    fields: [{ key: 'businessId', label: '所属业务', type: 'select', options: [] }, { key: 'name', label: '项目名称' }, { key: 'description', label: '业务介绍', type: 'textarea' }, { key: 'sortOrder', label: '排序', type: 'number' }, { key: 'status', label: '状态', type: 'select', options: statusOptions }]
  },
  references: {
    title: '检测依据管理',
    url: '/references',
    search: [{ key: 'name', label: '依据名称' }, { key: 'type', label: '依据类型', type: 'select', options: referenceTypes }, { key: 'status', label: '状态', type: 'select', options: statusOptions }],
    columns: [{ key: 'name', label: '依据名称' }, { key: 'type', label: '类型' }, { key: 'code', label: '编号' }, { key: 'publisher', label: '发布单位' }, { key: 'status', label: '状态' }, { key: 'updatedAt', label: '更新时间' }],
    fields: [{ key: 'name', label: '依据名称' }, { key: 'type', label: '依据类型', type: 'select', options: referenceTypes }, { key: 'code', label: '标准编号' }, { key: 'publisher', label: '发布单位' }, { key: 'publishDate', label: '发布日期', type: 'date' }, { key: 'implementDate', label: '实施日期', type: 'date' }, { key: 'description', label: '标准介绍', type: 'textarea' }, { key: 'content', label: '正文', type: 'textarea' }, { key: 'status', label: '状态', type: 'select', options: statusOptions }]
  },
  tools: {
    title: '工具管理',
    url: '/tools',
    search: [{ key: 'name', label: '工具名称' }, { key: 'type', label: '工具分类' }, { key: 'status', label: '状态', type: 'select', options: statusOptions }],
    columns: [{ key: 'name', label: '工具名称' }, { key: 'type', label: '分类' }, { key: 'version', label: '版本' }, { key: 'status', label: '状态' }, { key: 'updatedAt', label: '更新时间' }],
    fields: [{ key: 'name', label: '工具名称' }, { key: 'type', label: '工具分类' }, { key: 'version', label: '版本' }, { key: 'copyrightName', label: '软著名称' }, { key: 'copyrightNo', label: '软著编号' }, { key: 'description', label: '工具介绍', type: 'textarea' }, { key: 'functions', label: '功能模块', type: 'textarea' }, { key: 'status', label: '状态', type: 'select', options: statusOptions }]
  },
  users: {
    title: '用户管理',
    url: '/users',
    search: [{ key: 'username', label: '用户名' }, { key: 'role', label: '角色', type: 'select', options: roleOptions }, { key: 'status', label: '状态', type: 'select', options: statusOptions }],
    columns: [{ key: 'username', label: '用户名' }, { key: 'realName', label: '姓名' }, { key: 'role', label: '角色' }, { key: 'status', label: '状态' }, { key: 'updatedAt', label: '更新时间' }],
    fields: [{ key: 'username', label: '用户名' }, { key: 'password', label: '密码', type: 'password' }, { key: 'realName', label: '姓名' }, { key: 'role', label: '角色', type: 'select', options: roleOptions }, { key: 'status', label: '状态', type: 'select', options: statusOptions }]
  }
}

const config = computed(() => {
  const current = configs[props.kind]
  if (props.kind === 'test-items') {
    current.fields[0].options = businessOptions.value
  }
  return current
})
const query = reactive<Record<string, any>>({})
const form = reactive<Record<string, any>>({})
const page = reactive({ page: 1, size: 10 })
const records = ref<any[]>([])
const total = ref(0)
const drawerVisible = ref(false)
const editingId = ref<Id | null>(null)
const activeTab = ref('base')
const saving = ref(false)
const businesses = ref<any[]>([])
const references = ref<any[]>([])
const tools = ref<any[]>([])
const testItems = ref<any[]>([])
const attachments = ref<any[]>([])
const relations = reactive<{ referenceIds: Id[]; toolIds: Id[]; testItemIds: Id[] }>({ referenceIds: [], toolIds: [], testItemIds: [] })
const originalRelations = reactive<{ referenceIds: Id[]; toolIds: Id[]; testItemIds: Id[] }>({ referenceIds: [], toolIds: [], testItemIds: [] })

const supportsAttachments = computed(() => props.kind === 'test-items' || props.kind === 'references' || props.kind === 'tools')
const drawerSize = computed(() => props.kind === 'business' || props.kind === 'users' ? '680px' : '1000px')
const businessOptions = computed(() => businesses.value.map((item) => ({ label: item.name, value: item.id })))

async function load() {
  if (!businesses.value.length) await loadBusinesses()
  const data = await apiGet<PageResult<any>>(config.value.url, { ...query, page: page.page, size: page.size })
  records.value = data.records
  total.value = data.total
}

function reset() {
  Object.keys(query).forEach((key) => { query[key] = '' })
  page.page = 1
  load()
}

async function loadBusinesses() {
  businesses.value = (await apiGet<PageResult<any>>('/business', { page: 1, size: 200 })).records
}

async function loadOptions() {
  await loadBusinesses()
  if (props.kind === 'test-items' || props.kind === 'tools') {
    references.value = (await apiGet<PageResult<any>>('/references', { page: 1, size: 500 })).records
  }
  if (props.kind === 'test-items') {
    tools.value = (await apiGet<PageResult<any>>('/tools', { page: 1, size: 500 })).records
  }
  if (props.kind === 'tools' || props.kind === 'references') {
    testItems.value = (await apiGet<PageResult<any>>('/test-items', { page: 1, size: 500 })).records
  }
}

function clearEditor() {
  Object.keys(form).forEach((key) => delete form[key])
  relations.referenceIds = []
  relations.toolIds = []
  relations.testItemIds = []
  originalRelations.referenceIds = []
  originalRelations.toolIds = []
  originalRelations.testItemIds = []
  attachments.value = []
  form.status = 1
  activeTab.value = 'base'
}

async function openCreate() {
  editingId.value = null
  clearEditor()
  await loadOptions()
  drawerVisible.value = true
}

async function openEdit(row: any) {
  editingId.value = row.id
  clearEditor()
  await loadOptions()
  const detail = await apiGet<any>(`${config.value.url}/${row.id}`)
  if (props.kind === 'test-items') {
    Object.assign(form, detail.item)
    setRelation('referenceIds', detail.references)
    setRelation('toolIds', detail.tools)
  } else if (props.kind === 'tools') {
    Object.assign(form, detail.tool)
    setRelation('testItemIds', detail.testItems)
    setRelation('referenceIds', detail.references)
  } else if (props.kind === 'references') {
    Object.assign(form, detail.reference)
    setRelation('testItemIds', detail.testItems)
  } else {
    Object.assign(form, detail)
  }
  if (props.kind === 'users') form.password = ''
  attachments.value = detail.attachments || []
  drawerVisible.value = true
}

function setRelation(key: 'referenceIds' | 'toolIds' | 'testItemIds', rows: any[] = []) {
  relations[key] = rows.map((item) => item.id)
  originalRelations[key] = [...relations[key]]
}

async function save() {
  saving.value = true
  try {
    const payload = { ...form }
    if (props.kind === 'users' && editingId.value && !payload.password) delete payload.password
    const saved: any = editingId.value
      ? await apiPut(`${config.value.url}/${editingId.value}`, payload)
      : await apiPost(config.value.url, payload)
    const id = saved.id || editingId.value
    await syncRelations(id)
    ElMessage.success('保存成功')
    drawerVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function syncRelations(id: Id) {
  if (props.kind === 'test-items') {
    await syncReferenceIds(id, relations.referenceIds, originalRelations.referenceIds)
    await syncToolIds(id, relations.toolIds, originalRelations.toolIds)
  }
  if (props.kind === 'tools') {
    await syncToolTestItems(id, relations.testItemIds, originalRelations.testItemIds)
    await syncToolReferences(id, relations.referenceIds, originalRelations.referenceIds)
  }
  if (props.kind === 'references') {
    await syncReferenceTestItems(id, relations.testItemIds, originalRelations.testItemIds)
  }
}

async function syncReferenceIds(testItemId: Id, next: Id[], previous: Id[]) {
  const add = next.filter((id) => !previous.includes(id))
  const remove = previous.filter((id) => !next.includes(id))
  if (add.length) await apiPost(`/test-items/${testItemId}/references`, { referenceIds: add })
  await Promise.all(remove.map((referenceId) => apiDelete(`/test-items/${testItemId}/references/${referenceId}`)))
}

async function syncToolIds(testItemId: Id, next: Id[], previous: Id[]) {
  const add = next.filter((id) => !previous.includes(id))
  const remove = previous.filter((id) => !next.includes(id))
  if (add.length) await apiPost(`/test-items/${testItemId}/tools`, { toolIds: add })
  await Promise.all(remove.map((toolId) => apiDelete(`/test-items/${testItemId}/tools/${toolId}`)))
}

async function syncToolTestItems(toolId: Id, next: Id[], previous: Id[]) {
  const add = next.filter((id) => !previous.includes(id))
  const remove = previous.filter((id) => !next.includes(id))
  if (add.length) await apiPost(`/tools/${toolId}/test-items`, { testItemIds: add })
  await Promise.all(remove.map((testItemId) => apiDelete(`/tools/${toolId}/test-items/${testItemId}`)))
}

async function syncToolReferences(toolId: Id, next: Id[], previous: Id[]) {
  const add = next.filter((id) => !previous.includes(id))
  const remove = previous.filter((id) => !next.includes(id))
  if (add.length) await apiPost(`/tools/${toolId}/references`, { referenceIds: add })
  await Promise.all(remove.map((referenceId) => apiDelete(`/tools/${toolId}/references/${referenceId}`)))
}

async function syncReferenceTestItems(referenceId: Id, next: Id[], previous: Id[]) {
  const add = next.filter((id) => !previous.includes(id))
  const remove = previous.filter((id) => !next.includes(id))
  await Promise.all(add.map((testItemId) => apiPost(`/test-items/${testItemId}/references`, { referenceIds: [referenceId] })))
  await Promise.all(remove.map((testItemId) => apiDelete(`/test-items/${testItemId}/references/${referenceId}`)))
}

async function remove(row: any) {
  await apiDelete(`${config.value.url}/${row.id}`)
  ElMessage.success('删除成功')
  load()
}

function isLongTextColumn(key: string) {
  return ['description', 'content', 'functions'].includes(key)
}

function isOverflowColumn(key: string) {
  return !['status'].includes(key)
}

function columnWidth(key: string) {
  if (isLongTextColumn(key)) return 260
  if (['updatedAt', 'createdAt'].includes(key)) return 180
  if (['sortOrder', 'status'].includes(key)) return 100
  return 140
}

async function resetPassword(row: any) {
  await apiPut(`/users/${row.id}/reset-password`, { password: '123456' })
  ElMessage.success('密码已重置为 123456')
}

async function uploadAttachment(option: any) {
  if (!editingId.value) return
  try {
    const data = new FormData()
    data.append('file', option.file)
    data.append('ownerType', ownerType())
    data.append('ownerId', String(editingId.value))
    const attachment = await apiUpload<any>('/attachments/upload', data)
    attachments.value.unshift(attachment)
    option.onSuccess?.(attachment)
    ElMessage.success('上传成功')
  } catch (error) {
    option.onError?.(error)
  }
}

async function deleteAttachment(row: any) {
  await apiDelete(`/attachments/${row.id}`)
  attachments.value = attachments.value.filter((item) => item.id !== row.id)
  ElMessage.success('附件已删除')
}

function ownerType() {
  if (props.kind === 'test-items') return 'test_item'
  if (props.kind === 'references') return 'reference'
  return 'tool'
}

function businessName(id: Id) {
  return businesses.value.find((item) => item.id === id)?.name || id || '-'
}

function formatSize(size: number) {
  if (!size) return '-'
  if (size < 1024) return `${size} B`
  if (size < 1024 * 1024) return `${(size / 1024).toFixed(1)} KB`
  return `${(size / 1024 / 1024).toFixed(1)} MB`
}

watch(() => props.kind, () => {
  page.page = 1
  clearEditor()
  reset()
})

onMounted(load)
</script>
