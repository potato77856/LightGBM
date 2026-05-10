<template>
  <div class="order-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>我的订单</span>
          <div class="filter-buttons">
            <el-button-group>
              <el-button :type="statusFilter === '' ? 'primary' : ''" @click="statusFilter = ''; fetchOrders()">全部</el-button>
              <el-button :type="statusFilter === '0' ? 'primary' : ''" @click="statusFilter = '0'; fetchOrders()">待支付</el-button>
              <el-button :type="statusFilter === '1' ? 'primary' : ''" @click="statusFilter = '1'; fetchOrders()">待发货</el-button>
              <el-button :type="statusFilter === '2' ? 'primary' : ''" @click="statusFilter = '2'; fetchOrders()">已发货</el-button>
              <el-button :type="statusFilter === '3' ? 'primary' : ''" @click="statusFilter = '3'; fetchOrders()">已完成</el-button>
              <el-button :type="statusFilter === '6' ? 'primary' : ''" @click="statusFilter = '6'; fetchOrders()">退款中</el-button>
              <el-button :type="statusFilter === '7' ? 'primary' : ''" @click="statusFilter = '7'; fetchOrders()">已退款</el-button>
              <el-button :type="statusFilter === '8' ? 'primary' : ''" @click="statusFilter = '8'; fetchOrders()">退款被拒</el-button>
            </el-button-group>
          </div>
          <el-button type="primary" @click="$router.push('/')">继续购物</el-button>
        </div>
      </template>

      <div v-loading="loading">
        <el-collapse v-model="activeNames">
          <el-collapse-item v-for="order in filteredOrders" :key="order.id" :name="order.id">
            <template #title>
              <div class="order-title">
                <span>订单号：{{ order.orderNo }}</span>
                <el-tag :type="getStatusType(order.status)">{{ getStatusText(order.status) }}</el-tag>
                <span class="order-time">{{ formatDate(order.createTime) }}</span>
              </div>
            </template>
            
            <div class="order-content">
              <el-table :data="orderItems[order.id]" style="width: 100%" size="small">
                <el-table-column prop="productName" label="商品" />
                <el-table-column label="图片" width="80">
                  <template #default="scope">
                    <img :src="getProductImage(scope.row)" class="item-image" />
                  </template>
                </el-table-column>
                <el-table-column prop="price" label="单价" width="100">
                  <template #default="scope">
                    ¥{{ scope.row.price }}
                  </template>
                </el-table-column>
                <el-table-column prop="quantity" label="数量" width="80" />
                <el-table-column prop="subtotal" label="小计" width="100">
                  <template #default="scope">
                    ¥{{ scope.row.subtotal }}
                  </template>
                </el-table-column>
              </el-table>
              
              <div class="logistics-section" v-if="order.status >= 2">
                <el-divider content-position="left">
                  <el-tag type="primary">物流跟踪</el-tag>
                </el-divider>
                <div class="logistics-timeline">
                  <el-timeline>
                    <el-timeline-item
                      v-for="(item, index) in logisticsData[order.id] || []"
                      :key="index"
                      :timestamp="item.time"
                      :type="index === 0 ? 'primary' : ''">
                      {{ item.content }}
                    </el-timeline-item>
                  </el-timeline>
                  <el-button type="text" @click="viewLogistics(order.id)">查看详细物流</el-button>
                </div>
              </div>
              
              <div class="order-footer">
                <div class="logistics">
                  <el-tag type="info">{{ order.logisticsStatus || '暂无物流信息' }}</el-tag>
                </div>
                <div class="order-total">
                  订单总额：<span class="total-price">¥{{ order.totalAmount }}</span>
                </div>
                <div class="order-actions">
                  <el-button v-if="order.status === 2" type="primary" size="small" @click="confirmReceive(order.id)">确认收货</el-button>
                  <el-button v-if="order.status === 3" type="success" size="small" @click="writeReview(order)">评价商品</el-button>
                  <el-button v-if="order.status === 1 || order.status === 2 || order.status === 3" type="danger" size="small" @click="applyRefund(order)">申请退款</el-button>
                </div>
              </div>
            </div>
          </el-collapse-item>
        </el-collapse>

        <el-empty v-if="orders.length === 0 && !loading" description="暂无订单" />
      </div>
    </el-card>

    <el-dialog v-model="reviewDialogVisible" title="商品评价" width="600px">
      <el-form :model="reviewForm" label-width="80px">
        <el-form-item label="评分">
          <el-rate v-model="reviewForm.rating" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input type="textarea" v-model="reviewForm.content" :rows="4" placeholder="请输入您的评价..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReview">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'
import { addReview, requestRefund } from '@/api/index'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const loading = ref(false)
const orders = ref([])
const statusFilter = ref('')
const orderItems = ref({})
const activeNames = ref([])
const logisticsData = ref({})

const filteredOrders = computed(() => {
  if (!statusFilter.value) return orders.value
  return orders.value.filter(order => String(order.status) === statusFilter.value)
})
const reviewDialogVisible = ref(false)
const reviewForm = ref({
  rating: 5,
  content: '',
  orderId: null,
  productId: null
})

const getStatusType = (status) => {
  const types = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info', 6: 'danger', 7: 'success', 8: 'warning' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 0: '待支付', 1: '待发货', 2: '已发货', 3: '已完成', 6: '退款中', 7: '已退款', 8: '退款被拒' }
  return texts[status] || '未知'
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleString('zh-CN')
}

const getProductImage = (item) => {
  if (item.productImage && item.productImage.startsWith('http')) {
    return item.productImage
  }
  const seed = item.productId || 1
  return `https://picsum.photos/seed/${seed}/60/60`
}

const fetchOrders = async () => {
  loading.value = true
  try {
    const res = await axios.get(`http://localhost:8080/api/orders/user/${authStore.currentUserId}`)
    orders.value = res.data.data || []
    activeNames.value = orders.value.map(o => o.id)
    
    for (const order of orders.value) {
      const itemsRes = await axios.get(`http://localhost:8080/api/orders/${order.id}/items`)
      orderItems.value[order.id] = itemsRes.data.data || []
    }
  } catch (error) {
    ElMessage.error('获取订单失败')
  } finally {
    loading.value = false
  }
}

const confirmReceive = async (orderId) => {
  try {
    await axios.post(`http://localhost:8080/api/orders/complete/${orderId}`)
    ElMessage.success('确认收货成功')
    fetchOrders()
  } catch (error) {
    ElMessage.error('确认收货失败')
  }
}

const viewLogistics = async (orderId) => {
  try {
    const res = await axios.get(`http://localhost:8080/api/logistics/order/${orderId}`)
    const logistics = res.data.data
    if (logistics) {
      let timeline = []
      
      if (logistics.detail) {
        try {
          const parsedDetail = JSON.parse(logistics.detail)
          timeline = parsedDetail.map(item => ({
            time: formatLogisticsTime(item.time),
            content: item.content
          }))
        } catch (e) {
          console.error('解析物流详情失败', e)
        }
      }
      
      if (timeline.length === 0) {
        timeline = [
          { time: formatLogisticsTime(logistics.updateTime), content: `包裹已${logistics.status === 3 ? '送达' : '在途中'} - ${logistics.currentLocation || '未知位置'}` },
          { time: new Date(Date.now() - 86400000).toLocaleString(), content: '快递员正在派送中' },
          { time: new Date(Date.now() - 172800000).toLocaleString(), content: '包裹已到达目的地分拣中心' },
          { time: new Date(Date.now() - 259200000).toLocaleString(), content: '包裹已从发货地发出' }
        ]
      }
      
      logisticsData.value[orderId] = timeline
    }
  } catch (error) {
    console.error('获取物流信息失败', error)
    logisticsData.value[orderId] = [
      { time: new Date().toLocaleString(), content: '物流信息正在更新中...' }
    ]
  }
}

const formatLogisticsTime = (timeStr) => {
  if (!timeStr) return new Date().toLocaleString()
  try {
    return new Date(timeStr).toLocaleString('zh-CN')
  } catch {
    return timeStr
  }
}

const writeReview = (order) => {
  const items = orderItems.value[order.id]
  if (items && items.length > 0) {
    reviewForm.value = {
      rating: 5,
      content: '',
      orderId: order.id,
      productId: items[0].productId
    }
    reviewDialogVisible.value = true
  }
}

const submitReview = async () => {
  try {
    await addReview({
      userId: authStore.currentUserId,
      productId: reviewForm.value.productId,
      orderId: reviewForm.value.orderId,
      rating: reviewForm.value.rating,
      content: reviewForm.value.content
    })
    ElMessage.success('评价提交成功')
    reviewDialogVisible.value = false
  } catch (error) {
    ElMessage.error('评价提交失败')
  }
}

const applyRefund = async (order) => {
  try {
    const { value: reason } = await ElMessageBox.prompt('请输入退款原因（选填）', '退款申请', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
      inputPlaceholder: '请输入退款原因'
    })
    await requestRefund(order.id, reason || '用户申请退款')
    ElMessage.success('退款申请已提交，等待商家审核')
    fetchOrders()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('退款申请失败')
    }
  }
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.order-container {
  padding: 0;
  max-width: 100%;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 15px;
}

.filter-buttons {
  flex: 1;
  display: flex;
  justify-content: center;
}

.order-title {
  display: flex;
  align-items: center;
  gap: 15px;
  width: 100%;
}

.order-time {
  margin-left: auto;
  color: #909399;
  font-size: 14px;
}

.order-content {
  padding: 10px 0;
}

.item-image {
  width: 50px;
  height: 50px;
  object-fit: cover;
  border-radius: 4px;
}

.logistics-section {
  margin-top: 20px;
  background: #f5f7fa;
  padding: 15px;
  border-radius: 8px;
}

.logistics-timeline {
  max-height: 300px;
  overflow-y: auto;
}

.order-footer {
  margin-top: 15px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
  flex-wrap: wrap;
  gap: 10px;
}

.order-total {
  font-size: 16px;
}

.total-price {
  color: #f56c6c;
  font-size: 20px;
  font-weight: bold;
}

.order-actions {
  display: flex;
  gap: 8px;
}
</style>
