<template>
  <div class="merchant-order-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>订单管理</span>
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
        </div>
      </template>

      <el-table :data="filteredOrders" style="width: 100%" v-loading="loading">
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="receiver" label="收货人" width="100" />
        <el-table-column prop="phone" label="电话" width="120" />
        <el-table-column prop="address" label="地址" show-overflow-tooltip />
        <el-table-column prop="totalAmount" label="金额" width="100">
          <template #default="scope">
            <span class="amount">¥{{ scope.row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="logisticsStatus" label="物流" width="100" />
        <el-table-column label="下单时间" width="160">
          <template #default="scope">
            {{ formatDate(scope.row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button v-if="scope.row.status === 1" type="primary" size="small" @click="handleShipOrder(scope.row.id)">发货</el-button>
            <el-button v-if="scope.row.status === 6" type="success" size="small" @click="handleApproveRefund(scope.row)">同意退款</el-button>
            <el-button v-if="scope.row.status === 6" type="danger" size="small" @click="handleRejectRefund(scope.row)">拒绝退款</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="filteredOrders.length === 0 && !loading" description="暂无订单" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrdersByMerchantId, shipOrder, approveRefund, rejectRefund } from '@/api/index'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const loading = ref(false)
const orders = ref([])
const statusFilter = ref('')

const filteredOrders = computed(() => {
  if (!statusFilter.value) return orders.value
  return orders.value.filter(order => String(order.status) === statusFilter.value)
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

const fetchOrders = async () => {
  loading.value = true
  try {
    const res = await getOrdersByMerchantId(authStore.currentMerchantId)
    orders.value = res.data || []
  } catch (error) {
    ElMessage.error('获取订单失败')
  } finally {
    loading.value = false
  }
}

const handleShipOrder = async (orderId) => {
  try {
    await ElMessageBox.confirm('确定要发货吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await shipOrder(orderId)
    ElMessage.success('发货成功')
    fetchOrders()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('发货失败')
    }
  }
}

const handleApproveRefund = async (order) => {
  try {
    await ElMessageBox.confirm(`确定同意订单 ${order.orderNo} 的退款申请吗？`, '退款审核', {
      confirmButtonText: '同意',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await approveRefund(order.id)
    ElMessage.success('退款已同意')
    fetchOrders()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const handleRejectRefund = async (order) => {
  try {
    const { value: reason } = await ElMessageBox.prompt('请输入拒绝退款的原因', '退款审核', {
      confirmButtonText: '拒绝',
      cancelButtonText: '取消',
      type: 'warning',
      inputPlaceholder: '请输入拒绝原因'
    })
    if (reason) {
      await rejectRefund(order.id, reason)
      ElMessage.success('已拒绝退款申请')
      fetchOrders()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.merchant-order-container {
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
  justify-content: flex-end;
}

.amount {
  color: #f56c6c;
  font-weight: bold;
}
</style>
