<template>
  <el-container class="app-container">
    <el-header class="app-header" v-if="authStore.isUser">
      <div class="header-content">
        <h1 class="logo">🏠 智能家电推荐系统</h1>

        <div class="header-right">
          <el-menu
            :default-active="activeMenu"
            mode="horizontal"
            router
            class="header-menu"
          >
            <el-menu-item index="/">首页</el-menu-item>
            <el-menu-item index="/products">商品列表</el-menu-item>
            <el-menu-item index="/cart">购物车</el-menu-item>
            <el-menu-item index="/favorites">我的收藏</el-menu-item>
            <el-menu-item index="/orders">我的订单</el-menu-item>
            <el-menu-item index="/profile">个人中心</el-menu-item>
          </el-menu>
          <div class="user-info">
            <span class="welcome-text">欢迎，{{ authStore.user?.nickname || '用户' }}</span>
            <el-button type="primary" size="small" @click="handleLogout">退出登录</el-button>
          </div>
        </div>
      </div>
    </el-header>
    
    <el-header class="merchant-header" v-else-if="authStore.isMerchant">
      <div class="header-content">
        <h1 class="logo">🏪 商家后台管理</h1>

        <div class="header-right">
          <el-menu
            :default-active="activeMenu"
            mode="horizontal"
            router
            class="header-menu"
          >
            <el-menu-item index="/merchant/dashboard">数据看板</el-menu-item>
            <el-menu-item index="/merchant/products">商品管理</el-menu-item>
            <el-menu-item index="/merchant/orders">订单管理</el-menu-item>
          </el-menu>
          <div class="user-info">
            <span class="welcome-text">欢迎，{{ authStore.merchant?.name || '商家' }}</span>
            <el-button type="primary" size="small" @click="handleLogout">退出登录</el-button>
          </div>
        </div>
      </div>
    </el-header>
    
    <el-main class="app-main">
      <div class="main-container">
        <router-view />
      </div>
    </el-main>
    
    <el-footer class="app-footer">
      <p>© 2026 基于 LightGBM 的智能家电推荐与销售系统</p>
    </el-footer>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const activeMenu = computed(() => route.path)

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    authStore.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  } catch {
  }
}
</script>

<style scoped>
.app-container {
  min-height: 100vh;
  background-color: #f5f7fa;
  width: 100%;
}

.app-header,
.merchant-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 0;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  height: auto;
  min-height: 60px;
}

.header-content {
  max-width: var(--max-width-container);
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100%;
  padding: 0 var(--spacing-md);
  position: relative;
  min-height: 60px;
}

.logo {
  color: white;
  font-size: var(--font-size-xl);
  margin: 0;
  font-weight: 600;
  white-space: nowrap;
  z-index: 100;
}

.hamburger-btn {
  display: none;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  width: 44px;
  height: 44px;
  padding: 10px;
  background: transparent;
  border: none;
  cursor: pointer;
  z-index: 100;
}

.hamburger-line {
  width: 24px;
  height: 2px;
  background-color: white;
  margin: 3px 0;
  transition: var(--transition-base);
}

.header-right {
  display: flex;
  align-items: center;
  gap: var(--spacing-lg);
  flex: 1;
  justify-content: flex-end;
}

.header-menu {
  background: transparent;
  border: none;
  flex-wrap: nowrap;
}

.header-menu :deep(.el-menu--horizontal) {
  flex-wrap: nowrap;
}

.header-menu .el-menu-item {
  color: white;
  border-bottom: 2px solid transparent;
  padding: 0 12px;
  font-size: 14px;
}

.header-menu .el-menu-item:hover,
.header-menu .el-menu-item.is-active {
  background-color: rgba(255, 255, 255, 0.1);
  border-bottom-color: white;
}

.user-info {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.welcome-text {
  color: white;
  font-size: var(--font-size-sm);
  white-space: nowrap;
}

.app-main {
  padding: var(--spacing-lg) 0;
}

.main-container {
  width: 100%;
  max-width: var(--max-width-container);
  margin: 0 auto;
  padding: 0 var(--spacing-md);
}

.app-footer {
  text-align: center;
  color: var(--color-info);
  padding: var(--spacing-lg);
  background: white;
  border-top: 1px solid #e4e7ed;
}

.app-footer p {
  margin: 0;
  font-size: var(--font-size-sm);
}

@media (max-width: 767px) {
  .header-content {
    padding: var(--spacing-sm);
  }

  .logo {
    font-size: var(--font-size-lg);
  }

  .hamburger-btn {
    display: flex;
  }

  .header-right {
    position: fixed;
    top: 60px;
    left: 0;
    right: 0;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    flex-direction: column;
    padding: var(--spacing-lg);
    gap: var(--spacing-md);
    transform: translateY(-100%);
    opacity: 0;
    visibility: hidden;
    transition: all 0.3s ease;
    z-index: 99;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
  }

  .header-right.mobile-open {
    transform: translateY(0);
    opacity: 1;
    visibility: visible;
  }

  .header-menu {
    width: 100%;
    flex-direction: column;
  }

  .header-menu .el-menu-item {
    width: 100%;
    justify-content: center;
    border-bottom: 1px solid rgba(255, 255, 255, 0.2);
  }

  .user-info {
    width: 100%;
    flex-direction: column;
    gap: var(--spacing-sm);
  }

  .welcome-text {
    display: block;
    text-align: center;
  }

  .app-main {
    padding: var(--spacing-md) 0;
  }

  .main-container {
    padding: 0 var(--spacing-sm);
  }
}

@media (min-width: 768px) and (max-width: 1200px) {
  .header-content {
    padding: 0 var(--spacing-md);
  }

  .logo {
    font-size: var(--font-size-lg);
  }

  .welcome-text {
    display: none;
  }

  .header-menu .el-menu-item {
    padding: 0 8px;
    font-size: 13px;
  }
}
</style>
