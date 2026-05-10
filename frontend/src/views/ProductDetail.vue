<template>
  <div class="product-detail" v-loading="loading">
    <div v-if="product" class="detail-container">
      <div class="product-image-section">
        <img :src="getProductImage(product)" class="main-image" />
      </div>

      <div class="product-info-section">
        <h1 class="product-name">{{ product.name }}</h1>
        <el-tag size="large" type="primary" class="product-detail-category">{{ getCategoryName(product.categoryId) }}</el-tag>
        <div class="product-brand">品牌：{{ product.brand }}</div>
        <div class="product-price">¥{{ product.price }}</div>
        <div v-if="product.originalPrice" class="original-price">原价：¥{{ product.originalPrice }}</div>

        <div class="product-meta">
          <el-tag type="success" v-if="product.stock > 0">有货 ({{ product.stock }}件)</el-tag>
          <el-tag type="danger" v-else>暂时缺货</el-tag>
          <span class="sales">销量：{{ product.sales || 0 }}</span>
        </div>

        <div class="action-buttons">
          <el-button :type="isFavorited ? 'info' : 'warning'" size="large" @click="toggleFavorite">
            <el-icon><StarFilled v-if="isFavorited" /><Star v-else /></el-icon>
            {{ isFavorited ? '已收藏' : '收藏' }}
          </el-button>
          <el-button type="primary" size="large" @click="addToCart">
            加入购物车
          </el-button>
          <el-button type="success" size="large" @click="handleBuyNow">
            立即购买
          </el-button>
        </div>
      </div>
    </div>

    <el-tabs v-if="product" class="product-tabs" v-model="activeTab">
      <el-tab-pane label="商品详情" name="detail">
        <div class="tab-content">
          <div class="specs-section">
            <h3>📋 规格参数</h3>
            <el-descriptions :column="2" border v-if="product.specs">
              <el-descriptions-item v-for="(value, key) in parseSpecs(product.specs)" :key="key">
                <template #label>{{ key }}</template>
                {{ value }}
              </el-descriptions-item>
            </el-descriptions>
            <el-empty v-else description="暂无规格参数" />
          </div>
          <div class="description-section">
            <h3>📝 商品描述</h3>
            <p>{{ product.description || '这是一款高品质的智能家电产品，采用先进技术，为您的生活带来便利。' }}</p>
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="用户评价" name="reviews">
        <div class="tab-content">
          <div class="reviews-header">
            <h3>💬 用户评价 ({{ reviews.length }})</h3>
          </div>
          <el-card v-for="review in reviews" :key="review.id" class="review-card" shadow="hover">
            <div class="review-header">
              <el-avatar :size="40">U{{ review.userId }}</el-avatar>
              <div class="review-user">
                <div class="review-username">用户{{ review.userId }}</div>
                <el-rate v-model="review.rating" disabled show-score />
              </div>
              <span class="review-time">{{ formatTime(review.createTime) }}</span>
            </div>
            <div class="review-content">{{ review.content }}</div>
          </el-card>
          <el-empty v-if="reviews.length === 0" description="暂无评价" />
        </div>
      </el-tab-pane>
    </el-tabs>

    <el-empty v-else description="商品不存在" />
    
    <el-dialog v-model="checkoutDialogVisible" title="确认订单" width="500px">
      <el-form :model="orderForm" label-width="80px">
        <el-form-item label="商品">
          <span>{{ product?.name }}</span>
        </el-form-item>
        <el-form-item label="单价">
          <span style="color: #f56c6c; font-weight: bold;">¥{{ product?.price }}</span>
        </el-form-item>
        <el-form-item label="收货人">
          <el-input v-model="orderForm.receiver" placeholder="请输入收货人姓名" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="orderForm.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="orderForm.address" type="textarea" :rows="3" placeholder="请输入收货地址" />
        </el-form-item>
        <el-form-item label="总金额">
          <span style="color: #f56c6c; font-size: 20px; font-weight: bold;">¥{{ product?.price }}</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="checkoutDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitOrder" :loading="submitting">提交订单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Star, StarFilled } from '@element-plus/icons-vue'
import {
  getProductById,
  getReviewsByProductId,
  checkFavorite,
  addFavorite,
  removeFavorite,
  addToCart as addToCartApi,
  recordBehavior,
  getCategories,
  getUserById
} from '@/api/index'
import { useAuthStore } from '@/stores/auth'
import axios from 'axios'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const product = ref(null)
const reviews = ref([])
const loading = ref(false)
const activeTab = ref('detail')
const isFavorited = ref(false)
const categories = ref([])
const checkoutDialogVisible = ref(false)
const submitting = ref(false)

const orderForm = ref({
  receiver: '',
  phone: '',
  address: ''
})

const getProductImage = (p) => {
  if (p.image && p.image.startsWith('http')) {
    return p.image
  }
  const seed = p.id || 1
  return `https://picsum.photos/seed/${seed}/600/600`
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

const parseSpecs = (specsStr) => {
  try {
    return JSON.parse(specsStr)
  } catch {
    return {}
  }
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

const fetchProductDetail = async () => {
  loading.value = true
  try {
    const productId = route.params.id
    const res = await getProductById(productId)
    product.value = res.data

    await Promise.all([
      fetchReviews(productId),
      checkIsFavorited(productId),
      recordBehavior(authStore.currentUserId, productId, 1)
    ])
  } catch (error) {
    ElMessage.error('获取商品详情失败')
  } finally {
    loading.value = false
  }
}

const fetchReviews = async (productId) => {
  try {
    const res = await getReviewsByProductId(productId)
    reviews.value = res.data || []
  } catch (error) {
    console.error('获取评价失败', error)
  }
}

const checkIsFavorited = async (productId) => {
  try {
    const res = await checkFavorite(authStore.currentUserId, productId)
    isFavorited.value = res.data
  } catch (error) {
    console.error('检查收藏状态失败', error)
  }
}

const toggleFavorite = async () => {
  try {
    if (isFavorited.value) {
      await removeFavorite(authStore.currentUserId, product.value.id)
      isFavorited.value = false
      ElMessage.success('已取消收藏')
    } else {
      await addFavorite(authStore.currentUserId, product.value.id)
      await recordBehavior(authStore.currentUserId, product.value.id, 2)
      isFavorited.value = true
      ElMessage.success('收藏成功')
    }
    await refreshRecommendationsAfterAction()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const addToCart = async () => {
  try {
    await addToCartApi(authStore.currentUserId, product.value.id, 1)
    await recordBehavior(authStore.currentUserId, product.value.id, 3)
    ElMessage.success(`已将 ${product.value.name} 加入购物车`)
    await refreshRecommendationsAfterAction()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '加入购物车失败，可能库存不足')
  }
}

const refreshRecommendationsAfterAction = async () => {
  try {
    await axios.get(`http://localhost:8080/api/recommend/${authStore.currentUserId}`, {
      params: { 
        topK: 8,
        refresh: true
      }
    })
    localStorage.setItem('needsRecommendationRefresh', 'true')
  } catch (error) {
    console.log('刷新推荐失败', error)
  }
}

const handleBuyNow = async () => {
  if (!product.value || product.value.stock === 0) {
    ElMessage.warning('商品暂时缺货')
    return
  }
  
  try {
    const res = await getUserById(authStore.currentUserId)
    const user = res.data
    if (user) {
      orderForm.value.receiver = user.receiverName || user.nickname || ''
      orderForm.value.phone = user.receiverPhone || user.phone || ''
      orderForm.value.address = user.address || ''
    }
  } catch (error) {
    console.error('获取用户信息失败', error)
  }
  checkoutDialogVisible.value = true
}

const submitOrder = async () => {
  if (!orderForm.value.receiver || !orderForm.value.phone || !orderForm.value.address) {
    ElMessage.warning('请填写完整的收货信息')
    return
  }
  
  submitting.value = true
  try {
    await addToCartApi(authStore.currentUserId, product.value.id, 1)
    
    const res = await axios.post('http://localhost:8080/api/orders/create', {
      userId: authStore.currentUserId,
      ...orderForm.value
    })
    
    ElMessage.success('订单创建成功！')
    
    await recordBehavior(authStore.currentUserId, product.value.id, 4)
    
    const orderId = res.data.data.id
    await axios.post(`http://localhost:8080/api/orders/pay/${orderId}`)
    ElMessage.success('支付成功！')
    
    await refreshRecommendationsAfterAction()
    
    checkoutDialogVisible.value = false
    router.push('/orders')
  } catch (error) {
    ElMessage.error('订单创建失败')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchCategories()
  fetchProductDetail()
})
</script>

<style scoped>
.product-detail {
  padding: 0 20px;
  max-width: 1400px;
  margin: 0 auto;
}

.detail-container {
  display: flex;
  gap: 40px;
  margin-top: 30px;
  background: white;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.product-image-section {
  flex: 1;
}

.main-image {
  width: 100%;
  max-width: 500px;
  height: 500px;
  object-fit: cover;
  border-radius: 8px;
}

.product-info-section {
  flex: 1;
}

.product-name {
  font-size: 28px;
  margin-bottom: 16px;
  color: #303133;
}

.product-detail-category {
  margin-bottom: 16px;
}

.product-brand {
  font-size: 16px;
  color: #909399;
  margin-bottom: 12px;
}

.product-price {
  font-size: 36px;
  color: #f56c6c;
  font-weight: bold;
  margin-bottom: 8px;
}

.original-price {
  font-size: 16px;
  color: #909399;
  text-decoration: line-through;
  margin-bottom: 20px;
}

.product-meta {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
}

.sales {
  color: #909399;
}

.action-buttons {
  display: flex;
  gap: 16px;
}

.product-tabs {
  margin-top: 30px;
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.tab-content {
  padding: 20px 0;
}

.specs-section,
.description-section {
  margin-bottom: 40px;
}

.specs-section h3,
.description-section h3,
.reviews-header h3 {
  font-size: 20px;
  margin-bottom: 20px;
  color: #303133;
}

.description-section p {
  line-height: 1.8;
  color: #606266;
  font-size: 16px;
}

.review-card {
  margin-bottom: 20px;
}

.review-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 12px;
}

.review-user {
  flex: 1;
}

.review-username {
  font-weight: bold;
  margin-bottom: 4px;
  color: #303133;
}

.review-time {
  color: #909399;
  font-size: 14px;
}

.review-content {
  color: #606266;
  line-height: 1.6;
}
</style>
