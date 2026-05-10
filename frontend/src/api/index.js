import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: 'http://localhost:8080/api',
  timeout: 10000
})

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 200) {
      return res
    } else {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
  },
  error => {
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

export const getProducts = () => {
  return request.get('/products')
}

export const getProductById = (id) => {
  return request.get(`/products/${id}`)
}

export const getHotProducts = (limit = 10) => {
  return request.get('/products/hot', { params: { limit } })
}

export const addProduct = (product) => {
  return request.post('/products', product)
}

export const updateProduct = (id, product) => {
  return request.put(`/products/${id}`, product)
}

export const updateProductStatus = (id, status) => {
  return request.put(`/products/${id}/status`, { status })
}

export const updateProductStock = (id, stock) => {
  return request.put(`/products/${id}/stock`, { stock })
}

export const updateProductPrice = (id, price) => {
  return request.put(`/products/${id}/price`, { price })
}

export const batchUpdateProductStatus = (ids, status) => {
  return request.post('/products/batch/status', { ids, status })
}

export const batchUpdateProductStock = (ids, stock) => {
  return request.post('/products/batch/stock', { ids, stock })
}

export const getProductsByMerchantId = (merchantId) => {
  return request.get(`/products/merchant/${merchantId}`)
}

export const getCategories = () => {
  return request.get('/categories')
}

export const getReviewsByProductId = (productId) => {
  return request.get(`/reviews/product/${productId}`)
}

export const getReviewsByUserId = (userId) => {
  return request.get(`/reviews/user/${userId}`)
}

export const addReview = (review) => {
  return request.post('/reviews', review)
}

export const getFavoritesByUserId = (userId) => {
  return request.get(`/favorites/user/${userId}`)
}

export const checkFavorite = (userId, productId) => {
  return request.get('/favorites/check', { params: { userId, productId } })
}

export const addFavorite = (userId, productId) => {
  return request.post('/favorites', { userId, productId })
}

export const removeFavorite = (userId, productId) => {
  return request.delete('/favorites', { params: { userId, productId } })
}

export const getCartByUserId = (userId) => {
  return request.get(`/cart/user/${userId}`)
}

export const addToCart = (userId, productId, quantity = 1) => {
  return request.post('/cart/add', { userId, productId, quantity })
}

export const updateCartItem = (id, quantity) => {
  return request.put(`/cart/${id}`, { quantity })
}

export const removeFromCart = (id) => {
  return request.delete(`/cart/${id}`)
}

export const clearCart = (userId) => {
  return request.delete(`/cart/clear/${userId}`)
}

export const getOrdersByUserId = (userId) => {
  return request.get(`/orders/user/${userId}`)
}

export const getOrdersByMerchantId = (merchantId) => {
  return request.get(`/orders/merchant/${merchantId}`)
}

export const getAllOrders = () => {
  return request.get('/orders')
}

export const getOrderItems = (orderId) => {
  return request.get(`/orders/${orderId}/items`)
}

export const createOrder = (userId, address, phone, receiver) => {
  return request.post('/orders/create', { userId, address, phone, receiver })
}

export const payOrder = (orderId) => {
  return request.post(`/orders/pay/${orderId}`)
}

export const shipOrder = (orderId) => {
  return request.post(`/orders/ship/${orderId}`)
}

export const completeOrder = (orderId) => {
  return request.post(`/orders/complete/${orderId}`)
}

export const requestRefund = (orderId, reason) => {
  return request.post(`/orders/refund/request/${orderId}`, { reason })
}

export const approveRefund = (orderId) => {
  return request.post(`/orders/refund/approve/${orderId}`)
}

export const rejectRefund = (orderId, reason) => {
  return request.post(`/orders/refund/reject/${orderId}`, { reason })
}

export const cancelOrder = (orderId) => {
  return request.post(`/orders/cancel/${orderId}`)
}

export const getLogisticsByOrderId = (orderId) => {
  return request.get(`/logistics/order/${orderId}`)
}

export const createLogistics = (logistics) => {
  return request.post('/logistics', logistics)
}

export const updateLogistics = (id, logistics) => {
  return request.put(`/logistics/${id}`, logistics)
}

export const getMerchantById = (id) => {
  return request.get(`/merchants/${id}`)
}

export const getNearbyMerchants = (lat, lng, limit = 10) => {
  return request.get('/merchants/nearby', { params: { lat, lng, limit } })
}

export const createChatSession = (userId) => {
  return request.post('/chat/session', { userId })
}

export const getChatSessions = (userId) => {
  return request.get(`/chat/sessions/${userId}`)
}

export const getChatMessages = (sessionId) => {
  return request.get(`/chat/messages/${sessionId}`)
}

export const sendChatMessage = (sessionId, sender, content) => {
  return request.post('/chat/message', { sessionId, sender, content })
}

export const getRecommendations = (userId, topK = 10) => {
  return request.get(`/recommend/${userId}`, { params: { topK } })
}

export const recordBehavior = (userId, productId, behaviorType, duration = 0) => {
  return request.post('/behavior/record', { userId, productId, behaviorType, duration })
}

export const getDashboardStats = (merchantId) => {
  const params = merchantId ? { merchantId } : {}
  return request.get('/analytics/dashboard', { params })
}

export const getQuarterlySales = (year = 2026, merchantId) => {
  const params = { year }
  if (merchantId) params.merchantId = merchantId
  return request.get('/analytics/quarterly', { params })
}

export const getSalesByBrand = (merchantId) => {
  const params = merchantId ? { merchantId } : {}
  return request.get('/analytics/brand', { params })
}

export const getSalesByCategory = (merchantId) => {
  const params = merchantId ? { merchantId } : {}
  return request.get('/analytics/category', { params })
}

export const getSalesStats = () => {
  return getDashboardStats()
}

export const getBrandStats = () => {
  return getSalesByBrand()
}

export const getUserById = (id) => {
  return request.get(`/users/${id}`)
}

export const updateUser = (id, user) => {
  return request.put(`/users/${id}`, user)
}

export default request
