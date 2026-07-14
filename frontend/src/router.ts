import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from './stores/auth'
import LoginView from './views/LoginView.vue'
import PortalLayout from './views/PortalLayout.vue'
import BusinessCenter from './views/BusinessCenter.vue'
import BusinessDetail from './views/BusinessDetail.vue'
import TestItemDetail from './views/TestItemDetail.vue'
import ToolCenter from './views/ToolCenter.vue'
import ToolDetail from './views/ToolDetail.vue'
import ReferenceCenter from './views/ReferenceCenter.vue'
import ReferenceDetail from './views/ReferenceDetail.vue'
import AdminLayout from './views/AdminLayout.vue'
import AdminCrud from './views/AdminCrud.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: LoginView },
    {
      path: '/',
      component: PortalLayout,
      children: [
        { path: '', redirect: '/business' },
        { path: 'business', component: BusinessCenter },
        { path: 'business/:id', component: BusinessDetail },
        { path: 'test-items/:id', component: TestItemDetail },
        { path: 'tools', component: ToolCenter },
        { path: 'tools/:id', component: ToolDetail },
        { path: 'references', component: ReferenceCenter },
        { path: 'references/:id', component: ReferenceDetail }
      ]
    },
    {
      path: '/admin',
      component: AdminLayout,
      children: [
        { path: '', redirect: '/admin/business' },
        { path: 'business', component: AdminCrud, props: { kind: 'business' } },
        { path: 'test-items', component: AdminCrud, props: { kind: 'test-items' } },
        { path: 'references', component: AdminCrud, props: { kind: 'references' } },
        { path: 'tools', component: AdminCrud, props: { kind: 'tools' } },
        { path: 'users', component: AdminCrud, props: { kind: 'users' } }
      ]
    }
  ]
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.path !== '/login' && !auth.token) return '/login'
  if (to.path.startsWith('/admin') && auth.user?.role !== 'admin') {
    ElMessage.error('无权限访问后台')
    return '/business'
  }
  if (to.path === '/login' && auth.token) return auth.user?.role === 'admin' ? '/admin' : '/business'
  return true
})

export default router
