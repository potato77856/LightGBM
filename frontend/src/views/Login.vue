<template>
  <div class="login-container">
    <div class="login-wrapper">
      <div class="left-panel">
        <div class="left-content">
          <img src="https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=realistic%20smart%20home%20living%20room%2C%20modern%20interior%2C%20smart%20tv%20on%20wall%2C%20smart%20lighting%2C%20clean%20and%20bright%2C%20photorealistic%2C%204K%20high%20quality%2C%20no%20watermark%2C%20no%20text&image_size=landscape_16_9" alt="Smart Home" class="hero-image">
          <div class="promo-text">
            <h1 class="promo-title">开启智能生活</h1>
            <p class="promo-subtitle">精选全球智能家电，让科技改变生活</p>
          </div>
        </div>
      </div>
      
      <div class="right-panel">
        <div class="form-container">
          <h2 class="form-title">{{ activeTab === 'user' ? (userMode === 'login' ? '欢迎回来' : '创建账号') : (merchantMode === 'login' ? '商家登录' : '商家入驻') }}</h2>
          
          <el-tabs v-model="activeTab" class="login-tabs">
            <el-tab-pane label="用户" name="user">
              <template v-if="userMode === 'login'">
                <el-form :model="userLoginForm" :rules="userRules" ref="userLoginFormRef" label-width="0">
                  <el-form-item prop="username">
                    <el-input v-model="userLoginForm.username" placeholder="请输入用户名" size="large">
                      <template #prefix>
                        <el-icon><User /></el-icon>
                      </template>
                    </el-input>
                  </el-form-item>
                  <el-form-item prop="password">
                    <el-input v-model="userLoginForm.password" type="password" placeholder="请输入密码" show-password size="large">
                      <template #prefix>
                        <el-icon><Lock /></el-icon>
                      </template>
                    </el-input>
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" :loading="loading" @click="handleUserLogin" size="large" style="width: 100%;">登录</el-button>
                  </el-form-item>
                </el-form>
                <div class="switch-link" @click="userMode = 'register'">
                  还没有账号？<span class="highlight">先注册</span>
                </div>
              </template>
              
              <template v-else>
                <el-form :model="userRegisterForm" :rules="userRegisterRules" ref="userRegisterFormRef" label-width="0">
                  <el-form-item prop="username">
                    <el-input v-model="userRegisterForm.username" placeholder="请输入用户名" size="large">
                      <template #prefix>
                        <el-icon><User /></el-icon>
                      </template>
                    </el-input>
                  </el-form-item>
                  <el-form-item prop="nickname">
                    <el-input v-model="userRegisterForm.nickname" placeholder="请输入昵称" size="large">
                      <template #prefix>
                        <el-icon><UserFilled /></el-icon>
                      </template>
                    </el-input>
                  </el-form-item>
                  <el-form-item prop="password">
                    <el-input v-model="userRegisterForm.password" type="password" placeholder="请输入密码" show-password size="large">
                      <template #prefix>
                        <el-icon><Lock /></el-icon>
                      </template>
                    </el-input>
                  </el-form-item>
                  <el-form-item prop="confirmPassword">
                    <el-input v-model="userRegisterForm.confirmPassword" type="password" placeholder="请再次输入密码" show-password size="large">
                      <template #prefix>
                        <el-icon><Lock /></el-icon>
                      </template>
                    </el-input>
                  </el-form-item>
                  <el-form-item prop="phone">
                    <el-input v-model="userRegisterForm.phone" placeholder="请输入手机号（可选）" size="large">
                      <template #prefix>
                        <el-icon><Phone /></el-icon>
                      </template>
                    </el-input>
                  </el-form-item>
                  <el-form-item>
                    <el-button type="success" :loading="loading" @click="handleUserRegister" size="large" style="width: 100%;">注册</el-button>
                  </el-form-item>
                </el-form>
                <div class="switch-link" @click="userMode = 'login'">
                  <span class="highlight">返回登录</span>
                </div>
              </template>
            </el-tab-pane>
            
            <el-tab-pane label="商家" name="merchant">
              <template v-if="merchantMode === 'login'">
                <el-form :model="merchantLoginForm" :rules="merchantRules" ref="merchantLoginFormRef" label-width="0">
                  <el-form-item prop="username">
                    <el-input v-model="merchantLoginForm.username" placeholder="请输入用户名" size="large">
                      <template #prefix>
                        <el-icon><User /></el-icon>
                      </template>
                    </el-input>
                  </el-form-item>
                  <el-form-item prop="password">
                    <el-input v-model="merchantLoginForm.password" type="password" placeholder="请输入密码" show-password size="large">
                      <template #prefix>
                        <el-icon><Lock /></el-icon>
                      </template>
                    </el-input>
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" :loading="loading" @click="handleMerchantLogin" size="large" style="width: 100%;">登录</el-button>
                  </el-form-item>
                </el-form>
                <div class="switch-link" @click="merchantMode = 'register'">
                  还没有账号？<span class="highlight">先注册</span>
                </div>
              </template>
              
              <template v-else>
                <el-form :model="merchantRegisterForm" :rules="merchantRegisterRules" ref="merchantRegisterFormRef" label-width="0">
                  <el-form-item prop="username">
                    <el-input v-model="merchantRegisterForm.username" placeholder="请输入用户名" size="large">
                      <template #prefix>
                        <el-icon><User /></el-icon>
                      </template>
                    </el-input>
                  </el-form-item>
                  <el-form-item prop="name">
                    <el-input v-model="merchantRegisterForm.name" placeholder="请输入店铺名称" size="large">
                      <template #prefix>
                        <el-icon><Shop /></el-icon>
                      </template>
                    </el-input>
                  </el-form-item>
                  <el-form-item prop="password">
                    <el-input v-model="merchantRegisterForm.password" type="password" placeholder="请输入密码" show-password size="large">
                      <template #prefix>
                        <el-icon><Lock /></el-icon>
                      </template>
                    </el-input>
                  </el-form-item>
                  <el-form-item prop="confirmPassword">
                    <el-input v-model="merchantRegisterForm.confirmPassword" type="password" placeholder="请再次输入密码" show-password size="large">
                      <template #prefix>
                        <el-icon><Lock /></el-icon>
                      </template>
                    </el-input>
                  </el-form-item>
                  <el-form-item prop="phone">
                    <el-input v-model="merchantRegisterForm.phone" placeholder="请输入手机号（可选）" size="large">
                      <template #prefix>
                        <el-icon><Phone /></el-icon>
                      </template>
                    </el-input>
                  </el-form-item>
                  <el-form-item>
                    <el-button type="success" :loading="loading" @click="handleMerchantRegister" size="large" style="width: 100%;">注册</el-button>
                  </el-form-item>
                </el-form>
                <div class="switch-link" @click="merchantMode = 'login'">
                  <span class="highlight">返回登录</span>
                </div>
              </template>
            </el-tab-pane>
          </el-tabs>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ElMessage } from 'element-plus'
import { User, Lock, Phone, UserFilled, Shop } from '@element-plus/icons-vue'

const router = useRouter()
const authStore = useAuthStore()

const activeTab = ref('user')
const userMode = ref('login')
const merchantMode = ref('login')
const loading = ref(false)

const userLoginFormRef = ref(null)
const userRegisterFormRef = ref(null)
const merchantLoginFormRef = ref(null)
const merchantRegisterFormRef = ref(null)

const userLoginForm = reactive({
  username: '',
  password: ''
})

const userRegisterForm = reactive({
  username: '',
  nickname: '',
  password: '',
  confirmPassword: '',
  phone: ''
})

const merchantLoginForm = reactive({
  username: '',
  password: ''
})

const merchantRegisterForm = reactive({
  username: '',
  name: '',
  password: '',
  confirmPassword: '',
  phone: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== userRegisterForm.password && value !== merchantRegisterForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const userRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const userRegisterRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const merchantRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const merchantRegisterRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  name: [{ required: true, message: '请输入店铺名称', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const handleUserLogin = async () => {
  if (!userLoginFormRef.value) return
  await userLoginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await authStore.loginUser(userLoginForm.username, userLoginForm.password)
        ElMessage.success('登录成功')
        router.push('/')
      } catch (error) {
        ElMessage.error(error.message || '登录失败')
      } finally {
        loading.value = false
      }
    }
  })
}

const handleUserRegister = async () => {
  if (!userRegisterFormRef.value) return
  await userRegisterFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await authStore.registerUser(
          userRegisterForm.username,
          userRegisterForm.password,
          userRegisterForm.nickname,
          userRegisterForm.phone
        )
        ElMessage.success('注册成功')
        router.push('/')
      } catch (error) {
        ElMessage.error(error.message || '注册失败')
      } finally {
        loading.value = false
      }
    }
  })
}

const handleMerchantLogin = async () => {
  if (!merchantLoginFormRef.value) return
  await merchantLoginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await authStore.loginMerchant(merchantLoginForm.username, merchantLoginForm.password)
        ElMessage.success('登录成功')
        router.push('/merchant/dashboard')
      } catch (error) {
        ElMessage.error(error.message || '登录失败')
      } finally {
        loading.value = false
      }
    }
  })
}

const handleMerchantRegister = async () => {
  if (!merchantRegisterFormRef.value) return
  await merchantRegisterFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await authStore.registerMerchant(
          merchantRegisterForm.username,
          merchantRegisterForm.password,
          merchantRegisterForm.name,
          merchantRegisterForm.phone
        )
        ElMessage.success('注册成功')
        router.push('/merchant/dashboard')
      } catch (error) {
        ElMessage.error(error.message || '注册失败')
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  width: 100vw;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  padding: 20px;
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
}

.login-wrapper {
  width: 100%;
  max-width: 1200px;
  height: 750px;
  display: flex;
  background: white;
  border-radius: 20px;
  box-shadow: 0 25px 80px rgba(0, 0, 0, 0.15);
  overflow: hidden;
}

.left-panel {
  flex: 1.3;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  position: relative;
}

.left-content {
  width: 100%;
  height: 100%;
  position: relative;
}

.hero-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.promo-text {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: linear-gradient(transparent 0%, rgba(0,0,0,0.7) 100%);
  padding: 80px 40px 40px;
  color: white;
}

.promo-title {
  font-size: 42px;
  font-weight: 700;
  margin: 0 0 10px 0;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.3);
}

.promo-subtitle {
  font-size: 18px;
  margin: 0;
  opacity: 0.95;
  text-shadow: 0 1px 5px rgba(0, 0, 0, 0.3);
}

.right-panel {
  flex: 0 0 480px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: #fafbfc;
}

.form-container {
  width: 100%;
  max-width: 380px;
}

.form-title {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
  margin-bottom: 30px;
  text-align: center;
}

.login-tabs {
  margin-top: 10px;
}

:deep(.el-tabs__header) {
  margin-bottom: 25px;
}

:deep(.el-tabs__nav-wrap::after) {
  display: none;
}

:deep(.el-tabs__item) {
  font-size: 16px;
  font-weight: 500;
  color: #909399;
  padding: 0 25px;
}

:deep(.el-tabs__item.is-active) {
  color: #409eff;
  font-weight: 600;
}

:deep(.el-tabs__active-bar) {
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  height: 3px;
  border-radius: 2px;
}

:deep(.el-form-item) {
  margin-bottom: 20px;
}

:deep(.el-input__wrapper) {
  border-radius: 10px;
  padding: 8px 15px;
  box-shadow: 0 0 0 1px #e4e7ed inset;
  transition: all 0.3s;
}

:deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #c0c4cc inset;
}

:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #409eff inset;
}

:deep(.el-button--primary) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 10px;
  font-weight: 600;
  font-size: 16px;
  padding: 12px 20px;
  margin-top: 10px;
  transition: all 0.3s;
}

:deep(.el-button--primary:hover) {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4);
}

:deep(.el-button--success) {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
  border: none;
  border-radius: 10px;
  font-weight: 600;
  font-size: 16px;
  padding: 12px 20px;
  margin-top: 10px;
  transition: all 0.3s;
}

:deep(.el-button--success:hover) {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(17, 153, 142, 0.4);
}

.switch-link {
  margin-top: 25px;
  text-align: center;
  color: #606266;
  cursor: pointer;
  font-size: 14px;
  transition: color 0.3s;
}

.switch-link:hover {
  color: #409eff;
}

.highlight {
  color: #409eff;
  font-weight: 600;
}

@media (max-width: 968px) {
  .login-wrapper {
    height: auto;
    flex-direction: column;
  }
  
  .left-panel {
    flex: none;
    height: 350px;
  }
  
  .promo-title {
    font-size: 28px;
  }
  
  .promo-subtitle {
    font-size: 14px;
  }
  
  .right-panel {
    flex: 1;
    padding: 40px 20px;
  }
}

@media (max-width: 480px) {
  .login-wrapper {
    border-radius: 12px;
  }
  
  .promo-title {
    font-size: 24px;
  }
  
  .form-title {
    font-size: 24px;
  }
}
</style>
