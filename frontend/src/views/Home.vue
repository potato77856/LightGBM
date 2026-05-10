<template>
  <div class="home">
    <el-carousel class="home-carousel" :height="carouselHeight" :interval="5000" arrow="always">
      <el-carousel-item v-for="product in hotProducts" :key="product.id" @click="goToDetail(product.id)">
        <div class="banner-item hot-product-banner">
          <div class="banner-content">
            <div class="banner-left">
              <h2 class="hot-label">🔥 热门商品</h2>
              <el-tag size="small" type="primary" class="product-category-tag">{{ getCategoryName(product.categoryId) }}</el-tag>
              <h3 class="product-name">{{ product.name }}</h3>
              <p class="product-brand">{{ product.brand }}</p>
              <p class="product-price">¥{{ product.price }}</p>
              <p class="product-sales">销量: {{ product.sales }}</p>
            </div>
            <div class="banner-right">
              <img :src="getProductImage(product)" class="banner-image" :alt="product.name" />
            </div>
          </div>
        </div>
      </el-carousel-item>
    </el-carousel>

    <section class="section">
      <div class="section-header">
        <h2 class="section-title">🔥 猜你喜欢 (当前用户: {{ authStore.user?.nickname || '用户' }})</h2>
        <el-button type="primary" :loading="recommendLoading" @click="refreshRecommendations">
          <el-icon><Refresh /></el-icon>
          刷新推荐
        </el-button>
      </div>
      <div v-loading="recommendLoading" element-loading-text="AI 正在为您推荐...">
        <div class="products-grid">
          <div v-for="(product, index) in recommendations" :key="product.id" class="product-card-wrapper">
            <el-card class="product-card" shadow="hover" @click="goToDetail(product.id)">
              <div class="product-badge" v-if="recommendationDetails[index]">
                <el-tag size="small" type="warning">推荐指数 {{ Math.min(100, Math.round(recommendationDetails[index].score * 100)) }}%</el-tag>
              </div>
              <img :src="getProductImage(product)" class="product-image" alt="product.name" />
              <div class="product-info">
                <el-tag size="small" type="success" class="product-category-card-tag">{{ getCategoryName(product.categoryId) }}</el-tag>
                <h3 class="product-name">{{ product.name }}</h3>
                <p class="product-desc">{{ product.brand }}</p>
                <p class="product-reason" v-if="recommendationDetails[index]">
                  <el-icon><ChatDotRound /></el-icon>
                  {{ recommendationDetails[index].reason }}
                </p>
                <div class="product-footer">
                  <span class="product-price">¥{{ product.price }}</span>
                  <el-button type="primary" size="small" @click.stop="addToCart(product)" class="touch-target">加入购物车</el-button>
                </div>
              </div>
            </el-card>
          </div>
        </div>
        <el-empty v-if="recommendations.length === 0 && !recommendLoading" description="暂无推荐商品" />
      </div>
    </section>

    <section class="section">
      <div class="section-header">
        <h2 class="section-title">📍 附近门店</h2>
        <el-button type="primary" size="small" :loading="locationLoading" @click="getCurrentLocation">
          <el-icon><Refresh /></el-icon>
          刷新位置
        </el-button>
      </div>
      <div class="stores-grid" v-loading="locationLoading">
        <el-card v-for="store in nearbyStores" :key="store.id" class="store-card">
          <h4>{{ store.name }}</h4>
          <p>{{ store.address }}</p>
          <p>距离: {{ store.distance }}km</p>
        </el-card>
        <el-empty v-if="nearbyStores.length === 0 && !locationLoading" description="暂无附近门店" />
      </div>
    </section>

    <div class="ai-float-button" @click="showAiChat = true">
      <el-icon class="ai-icon"><ChatDotRound /></el-icon>
      <span class="ai-text">AI 咨询</span>
    </div>

    <el-drawer v-model="showAiChat" title="🤖 智能家电助手" :size="drawerSize">
      <div class="ai-chat">
        <div class="chat-messages" ref="chatMessagesRef">
          <div v-for="msg in aiMessages" :key="msg.id" :class="['message', msg.isUser ? 'user' : 'ai']">
            <div class="message-avatar">
              <span v-if="msg.isUser">👤</span>
              <span v-else>🤖</span>
            </div>
            <div class="message-content">
              <p v-for="(line, index) in msg.content.split('\n')" :key="index">{{ line }}</p>
            </div>
          </div>
          <div v-if="aiLoading" class="message ai">
            <div class="message-avatar">🤖</div>
            <div class="message-content">
              <span class="typing">正在思考中...</span>
            </div>
          </div>
        </div>
        <div class="chat-input">
          <el-input 
            v-model="aiInput" 
            placeholder="请输入您的问题，例如：推荐、价格、物流..." 
            @keyup.enter="sendAiMessage"
            :disabled="aiLoading"
          />
          <el-button 
            type="primary" 
            @click="sendAiMessage" 
            :loading="aiLoading"
            class="touch-target"
          >
            发送
          </el-button>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, onMounted, onActivated, computed, nextTick, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Refresh, ChatDotRound } from '@element-plus/icons-vue'
import { getProducts, getCategories } from '@/api/index'
import { useAuthStore } from '@/stores/auth'
import axios from 'axios'

const router = useRouter()
const authStore = useAuthStore()
const chatMessagesRef = ref(null)

const hotProducts = ref([])
const categories = ref([])

const recommendations = ref([])
const recommendationDetails = ref([])
const recommendLoading = ref(false)
const allProducts = ref([])
const nearbyStores = ref([])
const locationLoading = ref(false)
const currentLocation = ref(null)

const showAiChat = ref(false)
const aiInput = ref('')
const aiMessages = ref([
  { id: 1, content: '您好！我是智能家电小助手，很高兴为您服务！请问有什么可以帮助您的？', isUser: false }
])
const chatSessionId = ref(null)
const aiLoading = ref(false)
const isRefreshing = ref(false)

const carouselHeight = computed(() => {
  const width = window.innerWidth
  if (width < 480) return '200px'
  if (width < 768) return '250px'
  return '400px'
})

const drawerSize = computed(() => {
  const width = window.innerWidth
  if (width < 768) return '100%'
  return '400px'
})

const getProductImage = (product) => {
  if (product.image && product.image.startsWith('http')) {
    return product.image
  }
  const seed = product.id || 1
  return `https://picsum.photos/seed/${seed}/400/300`
}

const getCategoryName = (categoryId) => {
  if (!categoryId) return ''
  const category = categories.value.find(c => c.id === categoryId)
  if (category) return category.name
  const categoryNames = ['冰箱', '洗衣机', '空调', '电视', '厨房电器', '吸尘器']
  return categoryNames[(categoryId - 1) % categoryNames.length] || ''
}

const fetchCategories = async () => {
  try {
    const res = await getCategories()
    categories.value = res.data || []
  } catch (error) {
    console.error('获取分类失败', error)
  }
}

const refreshRecommendations = () => {
  isRefreshing.value = true
  fetchRecommendations()
}

const fetchHotProducts = async () => {
  try {
    const res = await axios.get('http://localhost:8080/api/products/hot', {
      params: { limit: 6 }
    })
    hotProducts.value = res.data.data || []
  } catch (error) {
    console.error('获取热门商品失败', error)
    hotProducts.value = []
  }
}

const fetchRecommendations = async () => {
  recommendLoading.value = true
  recommendationDetails.value = []
  try {
    if (allProducts.value.length === 0) {
      const productsRes = await getProducts()
      allProducts.value = productsRes.data || []
    }

    let recList = []
    try {
      const recRes = await axios.get(`http://localhost:8080/api/recommend/${authStore.currentUserId}`, {
        params: { 
          topK: 8,
          refresh: isRefreshing.value
        }
      })
      recList = recRes.data.data || []
    } catch (e) {
      console.log('推荐服务不可用，使用热销商品', e)
    }

    if (recList.length > 0) {
      const productIds = recList.map(item => item.productId)
      recommendations.value = productIds
        .map(pid => allProducts.value.find(p => p.id === pid))
        .filter(Boolean)
      recommendationDetails.value = recList
    }

    if (recommendations.value.length === 0) {
      recommendations.value = allProducts.value.slice(0, 8)
      recommendationDetails.value = recommendations.value.map((p, i) => ({
        productId: p.id,
        score: 0.9 - i * 0.05,
        reason: '热门商品推荐'
      }))
    }
  } catch (error) {
    console.error('获取商品失败', error)
    recommendations.value = []
    recommendationDetails.value = []
  } finally {
    recommendLoading.value = false
    isRefreshing.value = false
  }
}

const recordBehavior = async (productId, behaviorType) => {
  try {
    await axios.post('http://localhost:8080/api/behavior/record', {
      userId: authStore.currentUserId,
      productId,
      behaviorType
    })
  } catch (error) {
    console.error('记录行为失败', error)
  }
}

const goToDetail = (id) => {
  router.push(`/product/${id}`)
}

const addToCart = async (product) => {
  try {
    await axios.post('http://localhost:8080/api/cart/add', {
      userId: authStore.currentUserId,
      productId: product.id,
      quantity: 1
    })
    await recordBehavior(product.id, 3)
    ElMessage.success(`已将 ${product.name} 加入购物车`)
    isRefreshing.value = true
    await fetchRecommendations()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '加入购物车失败，可能库存不足')
  }
}

const fetchNearbyStores = async (lat, lng) => {
  try {
    const res = await axios.get('http://localhost:8080/api/merchants/nearby', {
      params: { lat, lng, limit: 5 }
    })
    nearbyStores.value = (res.data.data || []).map((merchant, index) => ({
      id: merchant.id,
      name: merchant.name,
      address: merchant.address || '北京市朝阳区建国路' + (index + 1) + '号',
      distance: (Math.random() * 5 + 0.5).toFixed(1)
    }))
  } catch (error) {
    console.error('获取附近商家失败', error)
    useMockNearbyStores()
  }
}

const useMockNearbyStores = () => {
  nearbyStores.value = [
    { id: 1, name: '苏宁易购(中关村店)', address: '北京市海淀区中关村大街1号', distance: 2.3 },
    { id: 2, name: '国美电器(三里屯店)', address: '北京市朝阳区三里屯路19号', distance: 3.5 },
    { id: 3, name: '京东电器体验店', address: '北京市朝阳区建国路88号', distance: 4.2 }
  ]
}

const getCurrentLocation = () => {
  locationLoading.value = true
  
  if (!navigator.geolocation) {
    ElMessage.warning('您的浏览器不支持定位功能，将使用默认位置')
    useMockNearbyStores()
    locationLoading.value = false
    return
  }

  navigator.geolocation.getCurrentPosition(
    (position) => {
      const lat = position.coords.latitude
      const lng = position.coords.longitude
      currentLocation.value = { lat, lng }
      fetchNearbyStores(lat, lng)
      locationLoading.value = false
    },
    (error) => {
      console.warn('获取位置失败，使用默认位置', error)
      ElMessage.warning('无法获取您的位置，将使用默认位置')
      useMockNearbyStores()
      locationLoading.value = false
    },
    {
      enableHighAccuracy: true,
      timeout: 5000,
      maximumAge: 0
    }
  )
}

const initChatSession = async () => {
  try {
    const res = await axios.post('http://localhost:8080/api/chat/session', {
      userId: authStore.currentUserId
    })
    chatSessionId.value = res.data.data.id
  } catch (error) {
    console.error('创建会话失败', error)
  }
}

const loadChatMessages = async () => {
  if (!chatSessionId.value) return
  try {
    const res = await axios.get(`http://localhost:8080/api/chat/messages/${chatSessionId.value}`)
    const messages = res.data.data || []
    aiMessages.value = messages.map(msg => ({
      id: msg.id,
      content: msg.content,
      isUser: msg.sender === 1
    }))
  } catch (error) {
    console.error('加载消息失败', error)
  }
}

const sendAiMessage = async () => {
  if (!aiInput.value.trim()) return
  if (!chatSessionId.value) {
    await initChatSession()
  }
  
  const userContent = aiInput.value
  aiMessages.value.push({ id: Date.now(), content: userContent, isUser: true })
  aiInput.value = ''
  aiLoading.value = true
  
  try {
    await axios.post('http://localhost:8080/api/chat/message', {
      sessionId: chatSessionId.value,
      sender: 1,
      content: userContent
    })
    
    await new Promise(resolve => setTimeout(resolve, 500))
    await loadChatMessages()
  } catch (error) {
    console.error('发送消息失败', error)
    aiMessages.value.push({ 
      id: Date.now() + 1, 
      content: '抱歉，消息发送失败，请稍后再试。', 
      isUser: false 
    })
  } finally {
    aiLoading.value = false
  }
}

const scrollToBottom = () => {
  nextTick(() => {
    if (chatMessagesRef.value) {
      chatMessagesRef.value.scrollTop = chatMessagesRef.value.scrollHeight
    }
  })
}

watch(aiMessages, () => {
  scrollToBottom()
}, { deep: true })

watch(showAiChat, (newVal) => {
  if (newVal) {
    if (!chatSessionId.value) {
      initChatSession()
    } else {
      loadChatMessages()
    }
    nextTick(() => scrollToBottom())
  }
})

onMounted(() => {
  fetchCategories()
  fetchHotProducts()
  fetchRecommendations()
  getCurrentLocation()
  window.addEventListener('resize', () => {})
})

onActivated(() => {
  if (localStorage.getItem('needsRecommendationRefresh') === 'true') {
    localStorage.removeItem('needsRecommendationRefresh')
    isRefreshing.value = true
    fetchRecommendations()
  }
})
</script>

<style scoped>
.home {
  width: 100%;
}

.ai-float-button {
  position: fixed;
  bottom: 30px;
  right: 30px;
  z-index: 1000;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 14px 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-radius: 50px;
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 500;
}

.ai-float-button:hover {
  transform: translateY(-3px) scale(1.05);
  box-shadow: 0 12px 35px rgba(102, 126, 234, 0.5);
}

.ai-float-button:active {
  transform: translateY(-1px) scale(1.02);
}

.ai-icon {
  font-size: 20px;
}

.ai-text {
  font-size: 15px;
}

@media (max-width: 767px) {
  .ai-float-button {
    bottom: 20px;
    right: 20px;
    padding: 12px 18px;
  }
  
  .ai-icon {
    font-size: 18px;
  }
  
  .ai-text {
    font-size: 14px;
  }
}

.home-carousel {
  width: 100%;
}

.banner-item {
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  color: white;
  text-align: center;
  padding: var(--spacing-md);
}

.hot-product-banner {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  cursor: pointer;
  transition: transform 0.3s ease;
}

.hot-product-banner:hover {
  transform: scale(1.02);
}

.banner-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  max-width: 1000px;
  padding: 20px 40px;
}

.banner-left {
  flex: 1;
  text-align: left;
  color: white;
}

.hot-label {
  font-size: 16px;
  margin: 0 0 10px 0;
  opacity: 0.9;
}

.banner-left .product-name {
  font-size: 28px;
  font-weight: bold;
  margin: 0 0 10px 0;
  color: white;
}

.banner-left .product-brand {
  font-size: 18px;
  margin: 0 0 10px 0;
  opacity: 0.9;
}

.banner-left .product-price {
  font-size: 32px;
  font-weight: bold;
  margin: 0 0 10px 0;
  color: #ffd700;
}

.banner-left .product-sales {
  font-size: 14px;
  margin: 0;
  opacity: 0.8;
}

.product-category-tag {
  margin-bottom: 10px;
}

.product-category-card-tag {
  margin-bottom: 8px;
  width: fit-content;
}

.banner-right {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: center;
}

.banner-image {
  max-width: 300px;
  max-height: 300px;
  border-radius: 12px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.3);
}

@media (max-width: 768px) {
  .banner-content {
    flex-direction: column;
    text-align: center;
    padding: 20px;
  }
  
  .banner-left {
    text-align: center;
    margin-bottom: 20px;
  }
  
  .banner-left .product-name {
    font-size: 22px;
  }
  
  .banner-left .product-price {
    font-size: 26px;
  }
  
  .banner-image {
    max-width: 200px;
    max-height: 200px;
  }
}

.banner-item h2 {
  font-size: var(--font-size-3xl);
  margin-bottom: var(--spacing-md);
}

.banner-item p {
  font-size: var(--font-size-xl);
}

.section {
  margin-top: var(--spacing-2xl);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-lg);
  flex-wrap: wrap;
  gap: var(--spacing-md);
}

.section-title {
  font-size: var(--font-size-2xl);
  font-weight: bold;
  color: #303133;
  margin: 0;
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(1, minmax(0, 1fr));
  gap: var(--spacing-md);
}

.stores-grid {
  display: grid;
  grid-template-columns: repeat(1, minmax(0, 1fr));
  gap: var(--spacing-md);
}

.product-card-wrapper {
  width: 100%;
}

.product-card {
  cursor: pointer;
  position: relative;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.product-badge {
  position: absolute;
  top: var(--spacing-sm);
  left: var(--spacing-sm);
  z-index: 10;
}

.product-reason {
  font-size: var(--font-size-xs);
  color: var(--color-info);
  margin: var(--spacing-sm) 0;
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  line-height: 1.4;
}

.product-image {
  width: 100%;
  height: 200px;
  object-fit: cover;
}

.product-info {
  padding: var(--spacing-sm) 0;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.product-name {
  font-size: var(--font-size-base);
  margin: 0 0 var(--spacing-sm) 0;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.product-desc {
  font-size: var(--font-size-sm);
  color: var(--color-info);
  margin: 0 0 var(--spacing-sm) 0;
}

.product-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: var(--spacing-sm);
  margin-top: auto;
}

.product-price {
  font-size: var(--font-size-xl);
  color: var(--color-danger);
  font-weight: bold;
}

.store-card {
  height: 100%;
}

.store-card h4 {
  margin: 0 0 var(--spacing-sm) 0;
}

.store-card p {
  margin: var(--spacing-xs) 0;
  color: var(--color-info);
}

.ai-chat {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: var(--spacing-md);
}

.message {
  margin-bottom: var(--spacing-md);
  display: flex;
  gap: 10px;
  align-items: flex-start;
}

.message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  flex-shrink: 0;
}

.message.user .message-avatar {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.message-content {
  max-width: 75%;
  padding: 12px 16px;
  border-radius: 12px;
  background: #f5f7fa;
  word-wrap: break-word;
}

.message.user .message-content {
  background: #ecf5ff;
  color: #409eff;
}

.message-content p {
  margin: 4px 0;
  line-height: 1.6;
}

.typing {
  color: #909399;
  font-style: italic;
}

.chat-input {
  display: flex;
  gap: var(--spacing-sm);
  padding: var(--spacing-md);
  border-top: 1px solid #ebeef5;
}

@media (min-width: 640px) {
  .products-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (min-width: 768px) {
  .products-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  
  .stores-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (min-width: 1024px) {
  .products-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: var(--spacing-lg);
  }
  
  .stores-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: var(--spacing-lg);
  }
}

@media (min-width: 1280px) {
  .products-grid {
    grid-template-columns: repeat(4, minmax(0, 1fr));
  }
}

@media (max-width: 767px) {
  .section {
    margin-top: var(--spacing-xl);
  }

  .section-title {
    font-size: var(--font-size-lg);
  }

  .product-image {
    height: 180px;
  }

  .banner-item h2 {
    font-size: var(--font-size-2xl);
  }

  .banner-item p {
    font-size: var(--font-size-lg);
  }
}
</style>
