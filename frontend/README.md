# 基于 LightGBM 的智能家电推荐与销售系统 - Vue 3 前端

## 技术栈

- Vue 3 (Composition API)
- Vite (构建工具)
- Element Plus (UI 组件库)
- ECharts (图表库)
- Pinia (状态管理)
- Vue Router (路由管理)
- Axios (HTTP 客户端)

## 快速开始

### 1. 安装依赖
```bash
cd frontend
npm install
```

### 2. 启动开发服务器
```bash
npm run dev
```

### 3. 访问应用
打开浏览器访问: `http://localhost:5173`

---

## 项目结构

```
frontend/
├── src/
│   ├── api/
│   │   └── index.js           # API 接口封装
│   ├── router/
│   │   └── index.js           # 路由配置
│   ├── stores/
│   │   └── auth.js            # Pinia 状态管理（认证）
│   ├── styles/
│   │   ├── global.css         # 全局样式
│   │   └── variables.css      # CSS 变量
│   ├── views/
│   │   ├── Home.vue            # 首页（推荐商品）
│   │   ├── ProductList.vue     # 商品列表
│   │   ├── ProductDetail.vue   # 商品详情
│   │   ├── Cart.vue           # 购物车
│   │   ├── Favorite.vue        # 收藏夹
│   │   ├── OrderList.vue       # 用户订单
│   │   ├── Profile.vue         # 用户中心
│   │   ├── Login.vue           # 登录页
│   │   ├── MerchantProductList.vue  # 商家商品管理
│   │   ├── MerchantOrderList.vue    # 商家订单管理
│   │   └── Admin/
│   │       └── Dashboard.vue  # 商家数据看板
│   ├── App.vue               # 根组件
│   └── main.js              # 入口文件
├── index.html
├── package.json
├── vite.config.js
└── README.md
```

---

## 功能模块

### 用户端功能

#### 1. 首页 (Home.vue)
- 推荐商品展示（基于 LightGBM 算法）
- 商品搜索和分类筛选
- 加入购物车
- 收藏商品
- 查看商品详情
- 推荐指数动态更新

#### 2. 商品列表 (ProductList.vue)
- 所有商品展示
- 搜索功能
- 分类筛选
- 加入购物车
- 收藏商品

#### 3. 商品详情 (ProductDetail.vue)
- 商品详细信息
- 商品图片轮播
- 规格信息
- 加入购物车
- 立即购买
- 用户评价

#### 4. 购物车 (Cart.vue)
- 购物车商品列表
- 修改商品数量
- 删除商品
- 全选/反选
- 结算下单
- 删除后刷新推荐

#### 5. 收藏夹 (Favorite.vue)
- 收藏商品列表
- 取消收藏
- 加入购物车
- 查看商品详情

#### 6. 订单管理 (OrderList.vue)
- 订单列表
- 订单状态跟踪
- 订单详情
- 物流信息

#### 7. 用户中心 (Profile.vue)
- 用户信息编辑
- 收货地址管理

---

### 商家端功能

#### 1. 数据看板 (Admin/Dashboard.vue)
- 销售统计卡片
- 季度销售趋势图（2024-2026）
- 品牌销量占比饼图
- 分类销量分布图
- 热销商品 TOP5
- 数据刷新

#### 2. 商品管理 (MerchantProductList.vue)
- 商品列表
- 上架新商品
- 编辑商品信息
- 商品上架/下架
- 库存管理
- 价格管理
- 批量操作

#### 3. 订单管理 (MerchantOrderList.vue)
- 订单列表
- 订单详情
- 订单发货
- 订单完成
- 退款处理

---

## 路由配置

| 路径 | 组件 | 说明 |
|------|------|------|
| / | Home.vue | 首页 |
| /products | ProductList.vue | 商品列表 |
| /product/:id | ProductDetail.vue | 商品详情 |
| /cart | Cart.vue | 购物车 |
| /favorites | Favorite.vue | 收藏夹 |
| /orders | OrderList.vue | 用户订单 |
| /profile | Profile.vue | 用户中心 |
| /login | Login.vue | 登录页 |
| /merchant/dashboard | Admin/Dashboard.vue | 商家数据看板 |
| /merchant/products | MerchantProductList.vue | 商家商品管理 |
| /merchant/orders | MerchantOrderList.vue | 商家订单管理 |

---

## API 代理配置 (vite.config.js)

```javascript
server: {
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true
    }
  }
}
```

---

## 核心特性

1. **响应式布局**：适配桌面和移动端
2. **用户认证**：基于 Pinia 的状态管理
3. **推荐系统**：集成 LightGBM 推荐算法
4. **购物车管理**：完整的购物车功能
5. **订单流程**：从下单到支付的完整流程
6. **数据可视化**：ECharts 图表展示
7. **库存保护**：多层次库存检查
8. **实时更新**：页面间状态同步

---

## 开发说明

### 状态管理 (Pinia)
- `auth.js`: 用户和商家认证状态

### 全局样式
- `variables.css`: CSS 变量定义
- `global.css`: 全局样式

### 环境变量
通过 `vite.config.js` 配置代理，无需额外环境变量

---

## 构建部署

### 开发模式
```bash
npm run dev
```

### 生产构建
```bash
npm run build
```

### 预览构建结果
```bash
npm run preview
```
