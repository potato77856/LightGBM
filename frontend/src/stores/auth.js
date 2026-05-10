import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import axios from 'axios'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))
  const merchant = ref(JSON.parse(localStorage.getItem('merchant') || 'null'))
  const role = ref(localStorage.getItem('role') || '')

  const isAuthenticated = computed(() => !!token.value)
  const isUser = computed(() => role.value === 'user')
  const isMerchant = computed(() => role.value === 'merchant')
  const currentUserId = computed(() => user.value?.id || 1)
  const currentMerchantId = computed(() => merchant.value?.id || 1)

  const setAuth = (data) => {
    token.value = data.token
    role.value = data.role
    if (data.role === 'user') {
      user.value = data.user
      merchant.value = null
    } else {
      merchant.value = data.merchant
      user.value = null
    }
    
    localStorage.setItem('token', data.token)
    localStorage.setItem('role', data.role)
    if (data.user) {
      localStorage.setItem('user', JSON.stringify(data.user))
    } else {
      localStorage.removeItem('user')
    }
    if (data.merchant) {
      localStorage.setItem('merchant', JSON.stringify(data.merchant))
    } else {
      localStorage.removeItem('merchant')
    }
  }

  const loginUser = async (username, password) => {
    const res = await axios.post('http://localhost:8080/api/users/login', { username, password })
    if (res.data.code === 200) {
      setAuth(res.data.data)
      return true
    }
    throw new Error(res.data.message)
  }

  const loginMerchant = async (username, password) => {
    const res = await axios.post('http://localhost:8080/api/merchants/login', { username, password })
    if (res.data.code === 200) {
      setAuth(res.data.data)
      return true
    }
    throw new Error(res.data.message)
  }

  const registerUser = async (username, password, nickname, phone) => {
    const res = await axios.post('http://localhost:8080/api/users/register', { username, password, nickname, phone })
    if (res.data.code === 200) {
      setAuth(res.data.data)
      return true
    }
    throw new Error(res.data.message)
  }

  const registerMerchant = async (username, password, name, phone) => {
    const res = await axios.post('http://localhost:8080/api/merchants/register', { username, password, name, phone })
    if (res.data.code === 200) {
      setAuth(res.data.data)
      return true
    }
    throw new Error(res.data.message)
  }

  const logout = () => {
    token.value = ''
    user.value = null
    merchant.value = null
    role.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    localStorage.removeItem('merchant')
    localStorage.removeItem('role')
  }

  return {
    token,
    user,
    merchant,
    role,
    isAuthenticated,
    isUser,
    isMerchant,
    currentUserId,
    currentMerchantId,
    loginUser,
    loginMerchant,
    registerUser,
    registerMerchant,
    logout
  }
})
