<template>
  <div class="product-list">
    <div class="content">
      <h2 class="page-title">商品列表</h2>
      
      <div class="filter-section">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索商品名称或品牌..."
          clearable
          class="search-input"
          @input="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        
        <div class="category-filter">
          <span class="filter-label">分类筛选：</span>
          <el-button
            v-for="cat in categories"
            :key="cat.id"
            :type="selectedCategory === cat.id ? 'primary' : 'default'"
            size="small"
            @click="selectCategory(cat.id)"
          >
            {{ cat.name }}
          </el-button>
          <el-button
            type="info"
            size="small"
            @click="selectCategory(null)"
            :disabled="selectedCategory === null"
          >
            全部
          </el-button>
        </div>
      </div>

      <div v-loading="loading" element-loading-text="加载中..." class="products-container">
        <div v-if="filteredProducts.length === 0" class="empty-state">
          <el-empty description="暂无符合条件的商品" />
        </div>
        
        <div v-else class="products-grid">
          <div v-for="product in filteredProducts" :key="product.id" class="product-card-wrapper">
            <el-card class="product-card" shadow="hover" @click="goToDetail(product.id)">
              <img :src="getProductImage(product)" class="product-image" :alt="product.name" />
              <div class="product-info">
                <el-tag size="small" type="success" class="product-category-tag">
                  {{ getCategoryName(product.categoryId) }}
                </el-tag>
                <h3 class="product-name">{{ product.name }}</h3>
                <p class="product-brand">{{ product.brand }}</p>
                <div class="product-meta">
                  <span class="product-sales">销量: {{ product.sales || 0 }}</span>
                  <span class="product-stock" :class="{ 'out-of-stock': product.stock === 0 }">
                    {{ product.stock > 0 ? `库存: ${product.stock}` : '暂时缺货' }}
                  </span>
                </div>
                <div class="product-footer">
                  <span class="product-price">¥{{ product.price }}</span>
                  <div class="product-actions">
                    <el-button 
                      type="primary" 
                      size="small" 
                      @click.stop="addToCart(product)"
                      :disabled="product.stock === 0"
                      class="touch-target"
                    >
                      加入购物车
                    </el-button>
                    <el-button 
                      type="warning" 
                      size="small" 
                      @click.stop="toggleFavorite(product)"
                      class="touch-target"
                    >
                      <el-icon><Star v-if="!isFavorited(product.id)" /><StarFilled v-else /></el-icon>
                    </el-button>
                  </div>
                </div>
              </div>
            </el-card>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, Star, StarFilled } from '@element-plus/icons-vue'
import { getProducts, getCategories, addToCart as addToCartApi, addFavorite, removeFavorite } from '@/api/index'
import { useAuthStore } from '@/stores/auth'
import axios from 'axios'

const router = useRouter()
const authStore = useAuthStore()

const loading = ref(false)
const products = ref([])
const categories = ref([])
const searchKeyword = ref('')
const selectedCategory = ref(null)
const favorites = ref(new Set())

const filteredProducts = computed(() => {
  let result = products.value
  
  if (searchKeyword.value.trim()) {
    const keyword = searchKeyword.value.trim().toLowerCase()
    result = result.filter(p => 
      p.name.toLowerCase().includes(keyword) || 
      p.brand.toLowerCase().includes(keyword)
    )
  }
  
  if (selectedCategory.value) {
    result = result.filter(p => p.categoryId === selectedCategory.value)
  }
  
  return result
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

const handleSearch = () => {
}

const selectCategory = (categoryId) => {
  selectedCategory.value = categoryId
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
  } catch (error) {
    ElMessage.error('加入购物车失败')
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

const isFavorited = (productId) => {
  return favorites.value.has(productId)
}

const toggleFavorite = async (product) => {
  try {
    if (favorites.value.has(product.id)) {
      await removeFavorite(authStore.currentUserId, product.id)
      favorites.value.delete(product.id)
      ElMessage.success('已取消收藏')
    } else {
      await addFavorite(authStore.currentUserId, product.id)
      favorites.value.add(product.id)
      ElMessage.success('收藏成功')
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const loadProducts = async () => {
  loading.value = true
  try {
    const res = await getProducts()
    products.value = res.data || []
  } catch (error) {
    console.error('获取商品列表失败', error)
    ElMessage.error('获取商品列表失败')
  } finally {
    loading.value = false
  }
}

const loadCategories = async () => {
  try {
    const res = await getCategories()
    categories.value = res.data || []
  } catch (error) {
    console.error('获取分类失败', error)
  }
}

const loadFavorites = async () => {
  try {
    const res = await axios.get(`http://localhost:8080/api/favorites/user/${authStore.currentUserId}`)
    const favoriteList = res.data.data || []
    favorites.value = new Set(favoriteList.map(f => f.productId))
  } catch (error) {
    console.error('获取收藏列表失败', error)
  }
}

onMounted(() => {
  loadProducts()
  loadCategories()
  loadFavorites()
})
</script>

<style scoped>
.product-list {
  width: 100%;
}

.content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 20px;
}

.page-title {
  font-size: 28px;
  margin-bottom: 24px;
  color: #303133;
}

.filter-section {
  background: white;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.search-input {
  width: 100%;
  max-width: 400px;
  margin-bottom: 16px;
}

.category-filter {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.filter-label {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}

.products-container {
  min-height: 400px;
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.product-card-wrapper {
  cursor: pointer;
}

.product-card {
  height: 100%;
  transition: transform 0.3s ease;
}

.product-card:hover {
  transform: translateY(-4px);
}

.product-image {
  width: 100%;
  height: 200px;
  object-fit: cover;
  border-radius: 4px;
}

.product-info {
  padding-top: 12px;
}

.product-category-tag {
  margin-bottom: 8px;
}

.product-name {
  font-size: 16px;
  margin: 0 0 6px 0;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-brand {
  font-size: 14px;
  color: #909399;
  margin: 0 0 8px 0;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
  font-size: 13px;
}

.product-sales {
  color: #909399;
}

.product-stock {
  color: #67c23a;
}

.product-stock.out-of-stock {
  color: #f56c6c;
}

.product-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.product-price {
  font-size: 20px;
  color: #f56c6c;
  font-weight: bold;
}

.product-actions {
  display: flex;
  gap: 8px;
}

.touch-target {
  min-width: auto;
}

.empty-state {
  padding: 60px 0;
}

@media (max-width: 767px) {
  .content {
    padding: 0 12px;
  }
  
  .products-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }
  
  .product-image {
    height: 150px;
  }
  
  .product-name {
    font-size: 14px;
  }
  
  .product-price {
    font-size: 16px;
  }
  
  .filter-section {
    padding: 16px;
  }
}
</style>
