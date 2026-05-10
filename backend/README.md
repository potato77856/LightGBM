# 基于 LightGBM 的智能家电推荐与销售系统 - Java 后端

## 项目结构

```
backend/
├── pom.xml
├── README.md
├── sql/
│   ├── schema.sql              # 数据库表结构
│   ├── demo_data_complete.sql # 完整演示数据
│   ├── behavior_data.sql     # 用户行为数据
│   └── README.md
└── src/
    ├── main/
    │   ├── java/com/appliance/recommend/
    │   │   ├── ApplianceRecommendApplication.java  # 启动类
    │   │   ├── common/
    │   │   │   └── Result.java              # 统一响应结果
    │   │   ├── config/
    │   │   │   ├── CorsConfig.java          # CORS 跨域配置
    │   │   │   └── RestTemplateConfig.java  # RestTemplate 配置
    │   │   ├── controller/
    │   │   │   ├── ProductController.java      # 商品接口
    │   │   │   ├── CartController.java       # 购物车接口
    │   │   │   ├── OrderController.java     # 订单接口
    │   │   │   ├── FavoriteController.java    # 收藏接口
    │   │   │   ├── UserController.java      # 用户接口
    │   │   │   ├── MerchantController.java  # 商家接口
    │   │   │   ├── RecommendationController.java  # 推荐接口
    │   │   │   ├── UserBehaviorController.java  # 用户行为接口
    │   │   │   ├── ReviewController.java     # 评论接口
    │   │   │   ├── CategoryController.java   # 分类接口
    │   │   │   ├── LogisticsController.java  # 物流接口
    │   │   │   ├── ChatController.java      # 聊天接口
    │   │   │   └── AnalyticsController.java  # 数据分析接口
    │   │   ├── dto/
    │   │   │   ├── RecommendationRequest.java
    │   │   │   └── UserBehaviorDTO.java
    │   │   ├── entity/
    │   │   │   ├── Product.java
    │   │   │   ├── User.java
    │   │   │   ├── UserBehavior.java
    │   │   │   ├── Cart.java
    │   │   │   ├── Order.java
    │   │   │   ├── OrderItem.java
    │   │   │   ├── Favorite.java
    │   │   │   ├── Review.java
    │   │   │   ├── Category.java
    │   │   │   ├── Merchant.java
    │   │   │   ├── Logistics.java
    │   │   │   ├── ChatSession.java
    │   │   │   └── ChatMessage.java
    │   │   ├── mapper/
    │   │   │   ├── ProductMapper.java
    │   │   │   ├── UserMapper.java
    │   │   │   ├── UserBehaviorMapper.java
    │   │   │   ├── CartMapper.java
    │   │   │   ├── OrderMapper.java
    │   │   │   ├── OrderItemMapper.java
    │   │   │   ├── FavoriteMapper.java
    │   │   │   ├── ReviewMapper.java
    │   │   │   ├── CategoryMapper.java
    │   │   │   ├── MerchantMapper.java
    │   │   │   ├── LogisticsMapper.java
    │   │   │   ├── ChatSessionMapper.java
    │   │   │   └── ChatMessageMapper.java
    │   │   ├── service/
    │   │   │   ├── ProductService.java
    │   │   │   ├── UserService.java
    │   │   │   ├── UserBehaviorService.java
    │   │   │   ├── CartService.java
    │   │   │   ├── OrderService.java
    │   │   │   ├── OrderItemService.java
    │   │   │   ├── FavoriteService.java
    │   │   │   ├── ReviewService.java
    │   │   │   ├── CategoryService.java
    │   │   │   ├── MerchantService.java
    │   │   │   ├── LogisticsService.java
    │   │   │   ├── ChatService.java
    │   │   │   ├── RecommendationService.java
    │   │   │   └── AnalyticsService.java
    │   │   └── vo/
    │   │       └── RecommendationItemVO.java
    │   └── resources/
    │       └── application.yml
    └── test/
```

## 技术栈

- JDK 17+
- Spring Boot 3.1.5
- MyBatis-Plus 3.5.4
- MySQL 8.0
- Lombok
- Maven

## 快速开始

### 1. 初始化数据库

确保 MySQL 已安装并运行，然后执行：

```bash
# 方式一：使用批处理脚本（推荐）
init-db.bat

# 方式二：手动执行
mysql -u root -p < sql/schema.sql
mysql -u root -p appliance_recommend < sql/demo_data_complete.sql
mysql -u root -p appliance_recommend < sql/behavior_data.sql
```

### 2. 修改配置

编辑 `src/main/resources/application.yml`，修改数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/appliance_recommend?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
```

### 3. 启动 Python 推荐服务（重要！）

在启动 Java 后端前，请先确保 Python 推荐服务已启动：

```bash
cd ../algorithm-service
venv\Scripts\activate
python src/app.py
```

### 4. 启动 Java 后端

```bash
cd backend
mvn spring-boot:run
```

服务将在 http://localhost:8080 启动

## 核心功能模块

### 1. 商品管理
- 商品 CRUD 操作
- 商品上架/下架
- 库存管理
- 价格管理
- 批量操作

### 2. 用户管理
- 用户注册/登录
- 用户信息管理
- 收货地址管理

### 3. 购物车
- 添加购物车
- 修改数量
- 删除商品
- 库存检查

### 4. 订单管理
- 创建订单
- 订单支付
- 订单发货
- 订单完成
- 退款处理

### 5. 收藏管理
- 添加收藏
- 取消收藏
- 收藏列表

### 6. 推荐系统
- 调用 Python 算法服务
- 智能降级策略（Python 服务不可用时返回热门商品）
- 用户行为记录

### 7. 商家管理
- 商家商品管理
- 商家订单管理
- 销售数据分析

### 8. 数据分析
- 销售统计
- 季度销售趋势
- 品牌销量占比
- 分类销量分布

## 库存管理机制

### 多层次库存检查
1. **加购时检查库存
2. **修改购物车数量时检查
3. **创建订单时预检查
4. **支付时扣减库存（事务管理）

### 超卖防护
- 使用 @Transactional 事务管理
- 预库存检查
- 库存扣减原子操作

## 降级策略

当 Python 推荐服务不可用时，系统会自动使用降级策略：
1. 捕获 `ResourceAccessException`（连接超时、服务不可用）
2. 捕获其他通用异常
3. 返回按销量排序的热门商品列表

## 核心特性

1. **完整的 RESTful API**：商品、用户、订单、购物车、收藏、推荐等
2. **与 Python 推荐服务集成**：使用 RestTemplate 调用，超时配置
3. **智能降级策略**：Python 服务挂了不影响主系统
4. **CORS 配置**：允许 Vue 前端跨域访问
5. **MyBatis-Plus**：简化数据库操作
6. **事务管理**：确保数据一致性
7. **库存保护**：多层次库存检查，防止超卖
