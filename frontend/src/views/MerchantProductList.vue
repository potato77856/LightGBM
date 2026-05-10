<template>
  <div class="merchant-product-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>📦 商品管理</span>
          <div class="header-actions">
            <el-button type="success" @click="showAddDialog">
              <el-icon><Plus /></el-icon>
              上架新商品
            </el-button>
            <el-button type="primary" :disabled="selectedIds.length === 0" @click="showBatchStatusDialog">
              批量上架/下架
            </el-button>
            <el-button type="warning" :disabled="selectedIds.length === 0" @click="showBatchStockDialog">
              批量修改库存
            </el-button>
          </div>
        </div>
      </template>

      <el-table
        :data="products"
        style="width: 100%"
        v-loading="loading"
        @selection-change="handleSelectionChange"
        row-key="id"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column label="图片" width="100">
          <template #default="scope">
            <img :src="getProductImage(scope.row)" class="product-image" />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="商品名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="brand" label="品牌" width="120" />
        <el-table-column prop="price" label="价格" width="120">
          <template #default="scope">
            <span class="price">¥{{ scope.row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.stock > 0 ? 'success' : 'danger'">
              {{ scope.row.stock }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sales" label="销量" width="80" />
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-switch
              v-model="scope.row.status"
              :active-value="1"
              :inactive-value="0"
              @change="updateStatus(scope.row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button size="small" @click="showEditDialog(scope.row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="batchStatusVisible" title="批量上架/下架" width="400px">
      <el-form :model="batchStatusForm" label-width="80px">
        <el-form-item label="操作">
          <el-radio-group v-model="batchStatusForm.status">
            <el-radio :label="1">上架</el-radio>
            <el-radio :label="0">下架</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="batchStatusVisible = false">取消</el-button>
        <el-button type="primary" @click="handleBatchStatus">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="batchStockVisible" title="批量修改库存" width="400px">
      <el-form :model="batchStockForm" label-width="80px">
        <el-form-item label="库存数量">
          <el-input-number v-model="batchStockForm.stock" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="batchStockVisible = false">取消</el-button>
        <el-button type="primary" @click="handleBatchStock">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="editDialogVisible" title="编辑商品" width="600px">
      <el-form :model="editForm" label-width="100px">
        <el-form-item label="商品名称">
          <el-input v-model="editForm.name" />
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="editForm.price" :precision="2" :min="0" />
        </el-form-item>
        <el-form-item label="库存">
          <el-input-number v-model="editForm.stock" :min="0" />
        </el-form-item>
        <el-form-item label="商品描述">
          <el-input v-model="editForm.description" type="textarea" :rows="4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleEdit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="addDialogVisible" title="上架新商品" width="600px">
      <el-form :model="addForm" label-width="100px" :rules="addRules" ref="addFormRef">
        <el-form-item label="商品分类" prop="categoryId">
          <el-select v-model="addForm.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="addForm.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="品牌" prop="brand">
          <el-input v-model="addForm.brand" placeholder="请输入品牌名称" />
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="addForm.price" :precision="2" :min="0" style="width: 100%" placeholder="请输入价格" />
        </el-form-item>
        <el-form-item label="原价" prop="originalPrice">
          <el-input-number v-model="addForm.originalPrice" :precision="2" :min="0" style="width: 100%" placeholder="请输入原价" />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="addForm.stock" :min="0" style="width: 100%" placeholder="请输入库存数量" />
        </el-form-item>
        <el-form-item label="商品图片" prop="image">
          <el-input v-model="addForm.image" placeholder="请输入商品图片URL" />
        </el-form-item>
        <el-form-item label="商品描述" prop="description">
          <el-input v-model="addForm.description" type="textarea" :rows="4" placeholder="请输入商品描述" />
        </el-form-item>
        <el-form-item label="商品规格" prop="specs">
          <el-input v-model="addForm.specs" type="textarea" :rows="3" placeholder="请输入商品规格" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAdd">上架商品</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  getProductsByMerchantId,
  updateProductStatus,
  updateProductStock,
  updateProductPrice,
  updateProduct,
  batchUpdateProductStatus,
  batchUpdateProductStock,
  addProduct,
  getCategories
} from '@/api/index'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const loading = ref(false)
const products = ref([])
const categories = ref([])
const selectedIds = ref([])
const batchStatusVisible = ref(false)
const batchStockVisible = ref(false)
const editDialogVisible = ref(false)
const addDialogVisible = ref(false)
const addFormRef = ref(null)

const batchStatusForm = reactive({
  status: 1
})

const batchStockForm = reactive({
  stock: 0
})

const editForm = reactive({
  id: null,
  name: '',
  price: 0,
  stock: 0,
  description: ''
})

const addForm = reactive({
  categoryId: null,
  name: '',
  brand: '',
  price: 0,
  originalPrice: 0,
  stock: 0,
  image: '',
  description: '',
  specs: ''
})

const addRules = {
  categoryId: [{ required: true, message: '请选择商品分类', trigger: 'change' }],
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  brand: [{ required: true, message: '请输入品牌名称', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存数量', trigger: 'blur' }]
}

const getProductImage = (product) => {
  if (product.image && product.image.startsWith('http')) {
    return product.image
  }
  const seed = product.id || 1
  return `https://picsum.photos/seed/${seed}/80/80`
}

const fetchProducts = async () => {
  loading.value = true
  try {
    const res = await getProductsByMerchantId(authStore.currentMerchantId)
    products.value = res.data || []
  } catch (error) {
    ElMessage.error('获取商品列表失败')
  } finally {
    loading.value = false
  }
}

const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

const updateStatus = async (product) => {
  try {
    await updateProductStatus(product.id, product.status)
    ElMessage.success(product.status === 1 ? '上架成功' : '下架成功')
  } catch (error) {
    ElMessage.error('操作失败')
    fetchProducts()
  }
}

const showBatchStatusDialog = () => {
  batchStatusForm.status = 1
  batchStatusVisible.value = true
}

const handleBatchStatus = async () => {
  try {
    await batchUpdateProductStatus(selectedIds.value, batchStatusForm.status)
    ElMessage.success('批量操作成功')
    batchStatusVisible.value = false
    fetchProducts()
  } catch (error) {
    ElMessage.error('批量操作失败')
  }
}

const showBatchStockDialog = () => {
  batchStockForm.stock = 0
  batchStockVisible.value = true
}

const handleBatchStock = async () => {
  try {
    await batchUpdateProductStock(selectedIds.value, batchStockForm.stock)
    ElMessage.success('批量修改库存成功')
    batchStockVisible.value = false
    fetchProducts()
  } catch (error) {
    ElMessage.error('批量操作失败')
  }
}

const showEditDialog = (product) => {
  editForm.id = product.id
  editForm.name = product.name
  editForm.price = product.price
  editForm.stock = product.stock
  editForm.description = product.description || ''
  editDialogVisible.value = true
}

const handleEdit = async () => {
  try {
    await updateProduct(editForm.id, editForm)
    ElMessage.success('更新成功')
    editDialogVisible.value = false
    fetchProducts()
  } catch (error) {
    ElMessage.error('更新失败')
  }
}

const fetchCategories = async () => {
  try {
    const res = await getCategories()
    categories.value = res.data || []
  } catch (error) {
    console.error('获取分类列表失败', error)
  }
}

const showAddDialog = () => {
  addForm.categoryId = null
  addForm.name = ''
  addForm.brand = ''
  addForm.price = 0
  addForm.originalPrice = 0
  addForm.stock = 0
  addForm.image = ''
  addForm.description = ''
  addForm.specs = ''
  addDialogVisible.value = true
}

const handleAdd = async () => {
  if (!addFormRef.value) return
  await addFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const productData = {
          ...addForm,
          merchantId: authStore.currentMerchantId,
          status: 1,
          sales: 0
        }
        await addProduct(productData)
        ElMessage.success('商品上架成功')
        addDialogVisible.value = false
        fetchProducts()
      } catch (error) {
        ElMessage.error('商品上架失败')
      }
    }
  })
}

onMounted(() => {
  fetchProducts()
  fetchCategories()
})
</script>

<style scoped>
.merchant-product-container {
  padding: 0;
  max-width: 100%;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.product-image {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 4px;
}

.price {
  color: #f56c6c;
  font-weight: bold;
}
</style>
