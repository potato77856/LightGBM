<template>
  <div class="cart-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>购物车</span>
          <el-button type="primary" @click="$router.push('/')">继续购物</el-button>
        </div>
      </template>

      <el-table :data="cartItems" style="width: 100%" v-loading="loading">
        <el-table-column label="商品" width="300">
          <template #default="scope">
            <div class="product-info">
              <img :src="getProductImage(scope.row)" class="product-image" />
              <span>{{ scope.row.productName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="单价" width="120">
          <template #default="scope">
            ¥{{ scope.row.price }}
          </template>
        </el-table-column>
        <el-table-column label="数量" width="150">
          <template #default="scope">
            <el-input-number v-model="scope.row.quantity" :min="1" :max="scope.row.stock" @change="updateQuantity(scope.row)" />
          </template>
        </el-table-column>
        <el-table-column label="小计" width="120">
          <template #default="scope">
            ¥{{ (scope.row.price * scope.row.quantity).toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="scope">
            <el-button type="danger" size="small" @click="removeFromCart(scope.row.id, scope.row.productId)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="cart-footer" v-if="cartItems.length > 0">
        <div class="total">
          总计：<span class="total-price">¥{{ totalPrice.toFixed(2) }}</span>
        </div>
        <el-button type="primary" size="large" @click="handleCheckout">去结算</el-button>
      </div>

      <el-empty v-else description="购物车是空的" />
    </el-card>

    <el-dialog v-model="checkoutDialogVisible" title="确认订单" width="500px">
      <el-form :model="orderForm" label-width="80px">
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
          <span style="color: #f56c6c; font-size: 20px; font-weight: bold;">¥{{ totalPrice.toFixed(2) }}</span>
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
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'
import { useAuthStore } from '@/stores/auth'
import { getUserById } from '@/api'

const router = useRouter()
const authStore = useAuthStore()
const loading = ref(false)
const cartItems = ref([])
const checkoutDialogVisible = ref(false)
const submitting = ref(false)

const orderForm = ref({
  receiver: '',
  phone: '',
  address: ''
})

const totalPrice = computed(() => {
  return cartItems.value.reduce((sum, item) => sum + item.price * item.quantity, 0)
})

const getProductImage = (item) => {
  if (item.productImage && item.productImage.startsWith('http')) {
    return item.productImage
  }
  const seed = item.productId || 1
  return `https://picsum.photos/seed/${seed}/100/100`
}

const fetchCart = async () => {
  loading.value = true
  try {
    const res = await axios.get(`http://localhost:8080/api/cart/user/${authStore.currentUserId}`)
    const items = res.data.data || []
    
    const itemsWithProduct = await Promise.all(
      items.map(async (item) => {
        const productRes = await axios.get(`http://localhost:8080/api/products/${item.productId}`)
        const product = productRes.data.data
        return {
          ...item,
          productName: product.name,
          productImage: product.image,
          price: product.price,
          stock: product.stock
        }
      })
    )
    
    cartItems.value = itemsWithProduct
  } catch (error) {
    ElMessage.error('获取购物车失败')
  } finally {
    loading.value = false
  }
}

const updateQuantity = async (item) => {
  try {
    await axios.put('http://localhost:8080/api/cart/update', {
      cartId: item.id,
      quantity: item.quantity
    })
    ElMessage.success('数量更新成功')
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '更新数量失败，可能库存不足')
    fetchCart()
  }
}

const removeFromCart = async (cartId, productId) => {
  try {
    await ElMessageBox.confirm('确定要删除该商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await axios.delete(`http://localhost:8080/api/cart/remove/${cartId}`)
    ElMessage.success('删除成功')
    
    await refreshRecommendationsAfterRemove(productId)
    fetchCart()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const refreshRecommendationsAfterRemove = async (productId) => {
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

const handleCheckout = async () => {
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

const submitOrder = async () => {
  if (!orderForm.value.receiver || !orderForm.value.phone || !orderForm.value.address) {
    ElMessage.warning('请填写完整的收货信息')
    return
  }
  
  submitting.value = true
  try {
    const res = await axios.post('http://localhost:8080/api/orders/create', {
      userId: authStore.currentUserId,
      ...orderForm.value
    })
    
    ElMessage.success('订单创建成功！')
    
    for (const item of cartItems.value) {
      await recordBehavior(item.productId, 4)
    }
    
    const orderId = res.data.data.id
    await axios.post(`http://localhost:8080/api/orders/pay/${orderId}`)
    ElMessage.success('支付成功！')
    
    checkoutDialogVisible.value = false
    router.push('/orders')
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '订单创建失败，可能库存不足')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchCart()
})
</script>

<style scoped>
.cart-container {
  padding: 20px;
  max-width: 100%;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.product-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.product-image {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 4px;
}

.cart-footer {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 20px;
}

.total {
  font-size: 18px;
}

.total-price {
  color: #f56c6c;
  font-size: 24px;
  font-weight: bold;
}
</style>
