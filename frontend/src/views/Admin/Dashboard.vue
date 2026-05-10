<template>
  <div class="dashboard">
    <div class="dashboard-content">
      <div class="header">
        <h1>📊 商家数据大屏</h1>
        <el-button type="primary" @click="fetchData">
          <el-icon><Refresh /></el-icon>
          刷新数据
        </el-button>
      </div>

      <el-row :gutter="20" class="stats-row">
        <el-col :xs="24" :sm="12" :md="6" :lg="6">
          <el-card class="stat-card">
            <div class="stat-icon" style="background: #409eff;">💰</div>
            <div class="stat-content">
              <div class="stat-value">¥{{ formatNumber(totalRevenue) }}</div>
              <div class="stat-label">总销售额</div>
            </div>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="12" :md="6" :lg="6">
          <el-card class="stat-card">
            <div class="stat-icon" style="background: #67c23a;">📦</div>
            <div class="stat-content">
              <div class="stat-value">{{ formatNumber(totalOrders) }}</div>
              <div class="stat-label">订单总数</div>
            </div>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="12" :md="6" :lg="6">
          <el-card class="stat-card">
            <div class="stat-icon" style="background: #e6a23c;">🏪</div>
            <div class="stat-content">
              <div class="stat-value">{{ formatNumber(totalProducts) }}</div>
              <div class="stat-label">商品总数</div>
            </div>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="12" :md="6" :lg="6">
          <el-card class="stat-card">
            <div class="stat-icon" style="background: #f56c6c;">⏳</div>
            <div class="stat-content">
              <div class="stat-value">{{ formatNumber(pendingOrders) }}</div>
              <div class="stat-label">待处理订单</div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" class="charts-row">
        <el-col :xs="24" :sm="24" :md="24" :lg="16">
          <el-card class="chart-card">
            <template #header>
              <div class="card-header">
                <span>📈 季度销售趋势</span>
                <el-select v-model="selectedYear" size="small" @change="fetchQuarterlyData">
                  <el-option :label="2024" :value="2024" />
                  <el-option :label="2025" :value="2025" />
                  <el-option :label="2026" :value="2026" />
                </el-select>
              </div>
            </template>
            <div ref="trendChartRef" class="chart-container"></div>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="24" :md="24" :lg="8">
          <el-card class="chart-card">
            <template #header>
              <span>🥧 品牌销量占比</span>
            </template>
            <div ref="brandChartRef" class="chart-container"></div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" class="charts-row">
        <el-col :xs="24" :sm="24" :md="24" :lg="12">
          <el-card class="chart-card">
            <template #header>
              <span>🏷️ 分类销量分布</span>
            </template>
            <div ref="categoryChartRef" class="chart-container"></div>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="24" :md="24" :lg="12">
          <el-card class="chart-card">
            <template #header>
              <span>🔥 热销商品 TOP5</span>
            </template>
            <el-table :data="topProducts" stripe style="width: 100%">
              <el-table-column prop="rank" label="排名" width="80">
                <template #default="{ row }">
                  <span :class="['rank-badge', row.rank <= 3 ? 'top' : '']">{{ row.rank }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="name" label="商品名称" show-overflow-tooltip />
              <el-table-column prop="sales" label="销量" />
              <el-table-column prop="revenue" label="销售额">
                <template #default="{ row }">¥{{ formatNumber(row.revenue) }}</template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import {
  getDashboardStats,
  getQuarterlySales,
  getSalesByBrand,
  getSalesByCategory,
  getProducts,
  getProductsByMerchantId
} from '@/api/index'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()

const trendChartRef = ref(null)
const brandChartRef = ref(null)
const categoryChartRef = ref(null)

let trendChart = null
let brandChart = null
let categoryChart = null

const selectedYear = ref(2026)
const totalRevenue = ref(0)
const totalOrders = ref(0)
const totalProducts = ref(0)
const pendingOrders = ref(0)

const quarterlyData = ref({ categories: [], sales: [] })
const brandData = ref([])
const categoryData = ref([])

const topProducts = ref([
  { rank: 1, name: '海尔智能冰箱 BCD-520WDGW', sales: 1250, revenue: 4998000 },
  { rank: 2, name: '格力空调 KFR-35GW', sales: 1100, revenue: 3298000 },
  { rank: 3, name: '小米扫地机器人 1S', sales: 980, revenue: 1959200 },
  { rank: 4, name: '美的滚筒洗衣机 MG100', sales: 850, revenue: 2549150 },
  { rank: 5, name: '华为智慧屏 V65', sales: 720, revenue: 4318560 }
])

const formatNumber = (num) => {
  if (num === null || num === undefined) return '0'
  return Number(num).toLocaleString()
}

const initTrendChart = () => {
  if (!trendChartRef.value) return
  trendChart = echarts.init(trendChartRef.value)
  updateTrendChart()
}

const updateTrendChart = () => {
  if (!trendChart) return
  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: (params) => {
        let result = params[0].axisValue + '<br/>'
        params.forEach(param => {
          result += `${param.marker}销售额: ¥${formatNumber(param.value)}<br/>`
        })
        return result
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: quarterlyData.value.categories || ['Q1', 'Q2', 'Q3', 'Q4']
    },
    yAxis: {
      type: 'value',
      axisLabel: {
        formatter: (value) => '¥' + (value / 10000).toFixed(0) + '万'
      }
    },
    series: [{
      name: '销售额',
      type: 'line',
      smooth: true,
      data: quarterlyData.value.sales || [0, 0, 0, 0],
      areaStyle: { opacity: 0.3 },
      itemStyle: { color: '#409eff' }
    }]
  }
  trendChart.setOption(option)
}

const initBrandChart = () => {
  if (!brandChartRef.value) return
  brandChart = echarts.init(brandChartRef.value)
  updateBrandChart()
}

const updateBrandChart = () => {
  if (!brandChart) return
  const data = brandData.value.brands?.map((brand, index) => ({
    name: brand,
    value: brandData.value.sales?.[index] || 0
  })) || []

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: ¥{c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [{
      name: '品牌占比',
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: {
        show: false,
        position: 'center'
      },
      emphasis: {
        label: {
          show: true,
          fontSize: 20,
          fontWeight: 'bold'
        }
      },
      labelLine: {
        show: false
      },
      data: data
    }]
  }
  brandChart.setOption(option)
}

const initCategoryChart = () => {
  if (!categoryChartRef.value) return
  categoryChart = echarts.init(categoryChartRef.value)
  updateCategoryChart()
}

const updateCategoryChart = () => {
  if (!categoryChart) return
  const categoryNames = ['冰箱', '洗衣机', '空调', '电视', '厨房电器', '吸尘器']
  const data = categoryData.value.categoryIds?.map((id, index) => ({
    name: categoryNames[(id - 1) % categoryNames.length] || `分类${id}`,
    value: categoryData.value.sales?.[index] || 0
  })) || []

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'value'
    },
    yAxis: {
      type: 'category',
      data: data.map(item => item.name).reverse()
    },
    series: [{
      name: '销量',
      type: 'bar',
      data: data.map(item => item.value).reverse(),
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#83bff6' },
          { offset: 0.5, color: '#188df0' },
          { offset: 1, color: '#188df0' }
        ])
      }
    }]
  }
  categoryChart.setOption(option)
}

const fetchData = async () => {
  try {
    const merchantId = authStore.currentMerchantId
    const [statsRes, quarterlyRes, brandRes, categoryRes, productsRes] = await Promise.all([
      getDashboardStats(merchantId),
      getQuarterlySales(selectedYear.value, merchantId),
      getSalesByBrand(merchantId),
      getSalesByCategory(merchantId),
      getProductsByMerchantId(merchantId)
    ])

    if (statsRes.data) {
      totalRevenue.value = statsRes.data.totalRevenue || 0
      totalOrders.value = statsRes.data.totalOrders || 0
      totalProducts.value = statsRes.data.totalProducts || 0
      pendingOrders.value = statsRes.data.pendingOrders || 0
    }

    if (quarterlyRes.data) {
      quarterlyData.value = quarterlyRes.data
    }

    if (brandRes.data) {
      brandData.value = brandRes.data
    }

    if (categoryRes.data) {
      categoryData.value = categoryRes.data
    }

    const products = productsRes.data || []
    topProducts.value = products
      .sort((a, b) => (b.sales || 0) - (a.sales || 0))
      .slice(0, 5)
      .map((p, index) => ({
        rank: index + 1,
        name: p.name,
        sales: p.sales || 0,
        revenue: (p.sales || 0) * (p.price || 0)
      }))

    nextTick(() => {
      updateTrendChart()
      updateBrandChart()
      updateCategoryChart()
    })
  } catch (error) {
    console.error('获取数据失败', error)
  }
}

const fetchQuarterlyData = async () => {
  try {
    const merchantId = authStore.currentMerchantId
    const res = await getQuarterlySales(selectedYear.value, merchantId)
    if (res.data) {
      quarterlyData.value = res.data
      nextTick(() => {
        updateTrendChart()
      })
    }
  } catch (error) {
    console.error('获取季度数据失败', error)
  }
}

const handleResize = () => {
  trendChart?.resize()
  brandChart?.resize()
  categoryChart?.resize()
}

onMounted(() => {
  nextTick(() => {
    initTrendChart()
    initBrandChart()
    initCategoryChart()
    fetchData()
  })
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  trendChart?.dispose()
  brandChart?.dispose()
  categoryChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.dashboard {
  background: #f0f2f5;
  min-height: 100vh;
}

.dashboard-content {
  padding: 0;
  max-width: 100%;
  margin: 0 auto;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 16px;
}

.header h1 {
  margin: 0;
  color: #303133;
  font-size: 28px;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  flex-shrink: 0;
}

.stat-content {
  flex: 1;
  min-width: 0;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.charts-row {
  margin-bottom: 20px;
}

.chart-card {
  height: 400px;
  display: flex;
  flex-direction: column;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.chart-container {
  width: 100%;
  flex: 1;
  min-height: 300px;
}

.rank-badge {
  display: inline-block;
  width: 28px;
  height: 28px;
  line-height: 28px;
  text-align: center;
  border-radius: 50%;
  background: #f0f2f5;
  color: #606266;
  font-weight: bold;
}

.rank-badge.top {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

@media (max-width: 1200px) {
  .dashboard-content {
    max-width: 100%;
    padding: 0 16px;
  }
  
  .header h1 {
    font-size: 24px;
  }
  
  .stat-value {
    font-size: 24px;
  }
  
  .stat-icon {
    width: 50px;
    height: 50px;
    font-size: 24px;
  }
  
  .chart-card {
    height: 360px;
  }
  
  .chart-container {
    min-height: 280px;
  }
}

@media (max-width: 992px) {
  .header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .header h1 {
    font-size: 22px;
  }
  
  .stat-value {
    font-size: 22px;
  }
  
  .stat-label {
    font-size: 13px;
  }
  
  .chart-card {
    height: 340px;
  }
  
  .chart-container {
    min-height: 260px;
  }
}

@media (max-width: 768px) {
  .dashboard-content {
    padding: 0 12px;
  }
  
  .header h1 {
    font-size: 20px;
  }
  
  .stat-card {
    padding: 10px;
    gap: 12px;
  }
  
  .stat-icon {
    width: 45px;
    height: 45px;
    font-size: 20px;
  }
  
  .stat-value {
    font-size: 20px;
  }
  
  .stat-label {
    font-size: 12px;
  }
  
  .chart-card {
    height: 320px;
  }
  
  .chart-container {
    min-height: 240px;
  }
}

@media (max-width: 576px) {
  .header h1 {
    font-size: 18px;
  }
  
  .stat-card {
    padding: 8px;
    gap: 10px;
  }
  
  .stat-icon {
    width: 40px;
    height: 40px;
    font-size: 18px;
  }
  
  .stat-value {
    font-size: 18px;
  }
  
  .stat-label {
    font-size: 11px;
  }
  
  .chart-card {
    height: 300px;
  }
  
  .chart-container {
    min-height: 220px;
  }
}
</style>
