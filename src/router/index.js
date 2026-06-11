import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import Layout from '@/components/Layout.vue'
import AdminLayout from '@/components/AdminLayout.vue'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { public: true, title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { public: true, title: '注册' }
  },
  {
    path: '/admin',
    component: AdminLayout,
    redirect: '/admin/users',
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/UserManagement.vue'),
        meta: { title: '用户管理', requiresAdmin: true }
      },
      {
        path: 'feedbacks',
        name: 'AdminFeedbacks',
        component: () => import('@/views/admin/UserFeedback.vue'),
        meta: { title: '用户反馈', requiresAdmin: true }
      },
      {
        path: 'announcements',
        name: 'AdminAnnouncements',
        component: () => import('@/views/admin/NoticeManagement.vue'),
        meta: { title: '公告管理', requiresAdmin: true }
      },
      {
        path: 'logs',
        name: 'AdminLogs',
        component: () => import('@/views/admin/SystemLogs.vue'),
        meta: { title: '日志查看', requiresAdmin: true }
      },
      {
        path: 'sale-audit',
        name: 'SaleAudit',
        component: () => import('@/views/admin/SaleAudit.vue'),
        meta: { title: '出售审核', requiresAdmin: true }
      }
    ]
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '个人仪表盘' }
      },
      {
        path: 'items',
        name: 'Items',
        component: () => import('@/views/Items.vue'),
        meta: { title: '物品管理' }
      },
      {
        path: 'items/add',
        name: 'ItemAdd',
        component: () => import('@/views/ItemForm.vue'),
        meta: { title: '添加物品' }
      },
      {
        path: 'items/edit/:id',
        name: 'ItemEdit',
        component: () => import('@/views/ItemForm.vue'),
        meta: { title: '编辑物品' }
      },
      {
        path: 'items/:id',
        name: 'ItemDetail',
        component: () => import('@/views/ItemDetail.vue'),
        meta: { title: '物品详情' }
      },
      {
        path: 'reminder/board',
        name: 'ReminderBoard',
        component: () => import('@/views/ReminderBoard.vue'),
        meta: { title: '效期提醒' }
      },
      {
        path: 'sale-market',
        name: 'SaleMarket',
        component: () => import('@/views/SaleMarket.vue'),
        meta: { title: '出售市场' }
      },
      {
        path: 'sale/:id',
        name: 'SaleDetail',
        component: () => import('@/views/SaleDetail.vue'),
        meta: { title: '出售详情' }
      },
      {
        path: 'seller/:userId',
        name: 'SellerProfile',
        component: () => import('@/views/SellerProfile.vue'),
        meta: { title: '卖家主页' }
      },
      {
        path: 'my-sales',
        name: 'MySales',
        component: () => import('@/views/MySales.vue'),
        meta: { title: '我的出售' }
      },
      {
        path: 'my-purchases',
        name: 'MyPurchases',
        component: () => import('@/views/MyPurchases.vue'),
        meta: { title: '我的购买' }
      },
      {
        path: 'sale/publish',
        name: 'PublishSale',
        component: () => import('@/views/PublishSale.vue'),
        meta: { title: '发布出售' }
      },
      {
        path: 'messages',
        name: 'MessageBoard',
        component: () => import('@/views/MessageBoard.vue'),
        meta: { title: '我的消息' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue'),
    meta: { title: '页面未找到' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  }
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()

  if (to.meta.title) {
    document.title = `${to.meta.title} - 日用品库存与效期管理系统`
  }

  if (to.meta.public) {
    if (userStore.isLoggedIn && (to.path === '/login' || to.path === '/register')) {
      if (userStore.isAdmin) {
        next('/admin/users')
      } else {
        next('/dashboard')
      }
      return
    }
    next()
    return
  }

  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    next('/login')
    return
  }

  if (to.meta.requiresAdmin && !userStore.isAdmin) {
    ElMessage.warning('您没有权限访问此页面')
    next('/dashboard')
    return
  }

  if (userStore.isAdmin && to.path !== '/admin' && !to.path.startsWith('/admin/')) {
    next('/admin/users')
    return
  }

  if (!userStore.isAdmin && (to.path === '/admin' || to.path.startsWith('/admin/'))) {
    next('/dashboard')
    return
  }

  next()
})

export default router
