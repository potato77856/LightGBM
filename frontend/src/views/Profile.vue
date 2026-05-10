<template>
  <div class="profile-container" v-loading="loading">
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">👤 个人中心</span>
        </div>
      </template>

      <el-tabs v-model="activeTab" class="profile-tabs">
        <el-tab-pane label="基本信息" name="basic">
          <el-form :model="basicForm" label-width="100px" class="profile-form">
            <el-form-item label="昵称">
              <el-input v-model="basicForm.nickname" placeholder="请输入昵称" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="basicForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="basicForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item label="年龄">
              <el-input-number v-model="basicForm.age" :min="1" :max="150" placeholder="请输入年龄" />
            </el-form-item>
            <el-form-item label="性别">
              <el-radio-group v-model="basicForm.gender">
                <el-radio :label="1">男</el-radio>
                <el-radio :label="2">女</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveBasicInfo">保存基本信息</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="收货地址" name="address">
          <div class="address-section">
            <div class="address-header">
              <h3>默认收货地址</h3>
            </div>
            <el-form :model="addressForm" label-width="100px" class="profile-form">
              <el-form-item label="收货人">
                <el-input v-model="addressForm.receiverName" placeholder="请输入收货人姓名" />
              </el-form-item>
              <el-form-item label="联系电话">
                <el-input v-model="addressForm.receiverPhone" placeholder="请输入联系电话" />
              </el-form-item>
              <el-form-item label="收货地址">
                <el-input
                  v-model="addressForm.address"
                  type="textarea"
                  :rows="3"
                  placeholder="请输入详细收货地址（省市区街道门牌号等）"
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="saveAddress">保存收货地址</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { getUserById, updateUser } from '@/api/index'

const authStore = useAuthStore()
const loading = ref(false)
const activeTab = ref('basic')

const basicForm = ref({
  nickname: '',
  phone: '',
  email: '',
  age: null,
  gender: 1
})

const addressForm = ref({
  receiverName: '',
  receiverPhone: '',
  address: ''
})

const fetchUserInfo = async () => {
  loading.value = true
  try {
    const res = await getUserById(authStore.currentUserId)
    const user = res.data
    
    basicForm.value = {
      nickname: user.nickname || '',
      phone: user.phone || '',
      email: user.email || '',
      age: user.age || null,
      gender: user.gender || 1
    }
    
    addressForm.value = {
      receiverName: user.receiverName || '',
      receiverPhone: user.receiverPhone || '',
      address: user.address || ''
    }
  } catch (error) {
    ElMessage.error('获取用户信息失败')
  } finally {
    loading.value = false
  }
}

const saveBasicInfo = async () => {
  try {
    await updateUser(authStore.currentUserId, {
      nickname: basicForm.value.nickname,
      phone: basicForm.value.phone,
      email: basicForm.value.email,
      age: basicForm.value.age,
      gender: basicForm.value.gender
    })
    ElMessage.success('基本信息保存成功')
    await fetchUserInfo()
  } catch (error) {
    ElMessage.error('保存基本信息失败')
  }
}

const saveAddress = async () => {
  try {
    await updateUser(authStore.currentUserId, {
      receiverName: addressForm.value.receiverName,
      receiverPhone: addressForm.value.receiverPhone,
      address: addressForm.value.address
    })
    ElMessage.success('收货地址保存成功')
    await fetchUserInfo()
  } catch (error) {
    ElMessage.error('保存收货地址失败')
  }
}

onMounted(() => {
  fetchUserInfo()
})
</script>

<style scoped>
.profile-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.profile-card {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: 20px;
  font-weight: 600;
}

.profile-tabs {
  margin-top: 10px;
}

.profile-form {
  max-width: 500px;
  margin-top: 20px;
}

.address-section {
  padding: 10px 0;
}

.address-header {
  margin-bottom: 20px;
}

.address-header h3 {
  margin: 0;
  color: #303133;
}
</style>
