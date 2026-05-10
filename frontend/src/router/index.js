import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { requiresAuth: true, role: 'user' }
  },
  {
    path: '/products',
    name: 'ProductList',
    component: () => import('@/views/ProductList.vue'),
    meta: { requiresAuth: true, role: 'user' }
  },
  {
    path: '/product/:id',
    name: 'ProductDetail',
    component: () => import('@/views/ProductDetail.vue'),
    meta: { requiresAuth: true, role: 'user' }
  },
  {
    path: '/cart',
    name: 'Cart',
    component: () => import('@/views/Cart.vue'),
    meta: { requiresAuth: true, role: 'user' }
  },
  {
    path: '/favorites',
    name: 'Favorites',
    component: () => import('@/views/Favorite.vue'),
    meta: { requiresAuth: true, role: 'user' }
  },
  {
    path: '/orders',
    name: 'OrderList',
    component: () => import('@/views/OrderList.vue'),
    meta: { requiresAuth: true, role: 'user' }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/Profile.vue'),
    meta: { requiresAuth: true, role: 'user' }
  },
  {
    path: '/merchant/products',
    name: 'MerchantProductList',
    component: () => import('@/views/MerchantProductList.vue'),
    meta: { requiresAuth: true, role: 'merchant' }
  },
  {
    path: '/merchant/orders',
    name: 'MerchantOrderList',
    component: () => import('@/views/MerchantOrderList.vue'),
    meta: { requiresAuth: true, role: 'merchant' }
  },
  {
    path: '/merchant/dashboard',
    name: 'MerchantDashboard',
    component: () => import('@/views/Admin/Dashboard.vue'),
    meta: { requiresAuth: true, role: 'merchant' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()
  
  if (to.meta.requiresAuth && !authStore.isAuthenticated) {
    next('/login')
  } else if (to.meta.role && authStore.role !== to.meta.role) {
    if (authStore.role === 'user') {
      next('/')
    } else if (authStore.role === 'merchant') {
      next('/merchant/dashboard')
    } else {
      next('/login')
    }
  } else if (to.path === '/login' && authStore.isAuthenticated) {
    if (authStore.role === 'user') {
      next('/')
    } else {
      next('/merchant/dashboard')
    }
  } else {
    next()
  }
})

export default router
