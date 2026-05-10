<template>
  <div class="favorite">
    <div class="content">
      <h2>我的收藏</h2>
      <el-row :gutter="20" v-loading="loading">
        <el-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4" v-for="item in favorites" :key="item.id">
          <el-card class="product-card" shadow="hover" @click="goToDetail(item.productId)">
            <img :src="getProductImage(item.product)" class="product-image" />
            <div class="product-info">
              <el-tag size="small" type="success" class="product-category-card-tag">{{ getCategoryName(item.product?.categoryId) }}</el-tag>
              <h3 class="product-name">{{ item.product?.name }}</h3>
              <p class="product-desc">{{ item.product?.brand }}</p>
              <div class="product-footer">
                <span class="product-price">¥{{ item.product?.price }}</span>
                <el-button type="danger" size="small" @click.stop="handleRemoveFavorite(item.productId)">取消收藏</el-button>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
      <el-empty v-if="favorites.length === 0 && !loading" description="暂无收藏商品" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getFavoritesByUserId, removeFavorite as removeFavoriteApi, getProducts, getCategories } from '@/api/index'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()
const favorites = ref([])
const allProducts = ref([])
const loading = ref(false)
const categories = ref([])

const getProductImage = (product) => {
  if (!product) return ''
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

const fetchFavorites = async () => {
  loading.value = true
  try {
    if (allProducts.value.length === 0) {
      const productsRes = await getProducts()
      allProducts.value = productsRes.data || []
    }

    const res = await getFavoritesByUserId(authStore.currentUserId)
    favorites.value = (res.data || []).map(item => ({
      ...item,
      product: allProducts.value.find(p => p.id === item.productId)
    }))
  } catch (error) {
    console.error('获取收藏失败', error)
    favorites.value = []
  } finally {
    loading.value = false
  }
}

const goToDetail = (id) => {
  router.push(`/product/${id}`)
}

const handleRemoveFavorite = async (productId) => {
  try {
    await ElMessageBox.confirm('确定要取消收藏吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await removeFavoriteApi(authStore.currentUserId, productId)
    ElMessage.success('已取消收藏')
    fetchFavorites()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

onMounted(() => {
  fetchCategories()
  fetchFavorites()
})
</script>

<style scoped>
.content {
  max-width: 100%;
  margin: 0 auto;
  padding: 0 20px;
}

.content h2 {
  font-size: 28px;
  margin-bottom: 20px;
  color: #303133;
}

.product-card {
  margin-bottom: 20px;
  cursor: pointer;
}

.product-image {
  width: 100%;
  height: 200px;
  object-fit: cover;
}

.product-info {
  padding: 12px 0;
}

.product-category-card-tag {
  margin-bottom: 8px;
  width: fit-content;
}

.product-name {
  font-size: 16px;
  margin: 0 0 8px 0;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.product-desc {
  font-size: 14px;
  color: #909399;
  margin: 0 0 12px 0;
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
</style>
