# 基于 LightGBM 的智能家电推荐与销售系统

---

## 🚀 快速启动

### 前置要求
- JDK 17+
- Python 3.9+
- Node.js 16+
- MySQL 8.0+
- Maven 3.5+

---

## 📋 一键启动项目（推荐）

使用项目根目录下的批处理脚本：

```cmd
start-all.bat
```

该脚本会自动：
1. 检查 MySQL 服务状态
2. 检查并安装 Python 依赖
3. 检查并复制 .env 配置文件
4. 依次启动三个服务（Python、Java、Vue）

---

## 📋 手动启动项目（三个终端）

### 终端 1：Python 算法服务
```cmd
cd algorithm-service
venv\Scripts\activate.bat
python src\app.py
```
**窗口保持打开**

---

### 终端 2：Java 后端服务
```cmd
cd backend
mvn spring-boot:run
```
**窗口保持打开**

---

### 终端 3：Vue 前端服务
```cmd
cd frontend
npm run dev
```
**窗口保持打开**

---

## 🌐 访问地址

- **前端首页**: http://localhost:5173
- **商家数据看板**: http://localhost:5173/admin/dashboard
- **Java 后端**: http://localhost:8080
- **Python API**: http://localhost:5000
- **Python 健康检查**: http://localhost:5000/health

---

## 🔴 停止项目

直接关闭三个服务窗口，或运行：
```cmd
stop-all.bat
```

---

## 📝 数据库配置

修改 `backend/src/main/resources/application.yml` 中的数据库密码：
```yaml
spring:
  datasource:
    password: 你的MySQL密码
```

修改 `algorithm-service/.env` 中的数据库密码（参考 .env.example）：
```
DB_PASSWORD=你的MySQL密码
```

### 数据库初始化（二选一）

#### 方式一：使用批处理脚本（推荐）
```cmd
init-db.bat
```

#### 方式二：手动执行
```bash
# 1. 创建表结构
mysql -u root -p < backend/sql/schema.sql

# 2. 导入演示数据
mysql -u root -p appliance_recommend < backend/sql/demo_data_complete.sql

# 3. 导入用户行为数据
mysql -u root -p appliance_recommend < backend/sql/behavior_data.sql
```

---

## 🎯 核心功能

### 用户端功能
- 首页推荐商品展示（基于 LightGBM 算法）
- 商品列表（搜索、分类筛选）
- 商品详情页
- 购物车管理
- 收藏夹管理
- 订单管理
- 用户行为记录（浏览、收藏、加购、购买）

### 商家端功能
- 数据看板（销售统计、图表可视化）
- 商品管理（上架、编辑、库存管理）
- 订单管理
- 季度销售数据查询（2024-2026）

### 推荐系统特性
- 基于 LightGBM 的个性化推荐
- 动态获取所有上架商品
- 购买降权策略
- 跨品类搭配推荐
- 多样性控制
- 新品自动纳入推荐池

---

## 🛠️ 训练推荐模型

如需使用真实数据库数据重新训练模型：

```bash
# 方法一：通过 API 触发
POST http://localhost:5000/api/train
Body: {"use_database": true}

# 方法二：直接运行训练脚本
cd algorithm-service/src
python train_model.py
```

---

## 📊 技术栈

| 层级 | 技术选型 |
|------|----------|
| 前端 | Vue 3 + Vite + Element Plus + ECharts + Pinia |
| 后端 | Java 17 + Spring Boot 3.1.5 + MyBatis-Plus |
| 算法 | Python + Flask + LightGBM + Pandas + Scikit-learn |
| 数据库 | MySQL 8.0 |
| 容器化 | Docker + Docker Compose |

---

## 📁 项目结构

```
LightGBM-3/
├── algorithm-service/      # Python 推荐算法服务
│   ├── src/
│   │   ├── app.py         # Flask API 服务
│   │   └── train_model.py # 模型训练脚本
│   ├── models/            # 训练好的模型文件
│   ├── requirements.txt   # Python 依赖
│   └── .env              # 环境配置
├── backend/               # Java 后端服务
│   ├── src/main/java/
│   │   └── com/appliance/recommend/
│   │       ├── controller/ # REST 控制器
│   │       ├── service/    # 业务逻辑
│   │       ├── mapper/     # 数据访问
│   │       └── entity/     # 实体类
│   ├── sql/               # 数据库脚本
│   └── pom.xml
├── frontend/              # Vue 3 前端
│   ├── src/
│   │   ├── views/         # 页面组件
│   │   ├── api/           # API 接口
│   │   └── router/        # 路由配置
│   └── package.json
├── start-all.bat         # 一键启动脚本
├── stop-all.bat          # 一键停止脚本
├── init-db.bat           # 数据库初始化脚本
├── clean_and_import.bat  # 数据库清理并重新导入
└── docker-compose.yml    # Docker 编排配置
```

---

## 🔐 默认账号

### 用户账号（密码：123456）
- user1 - 张伟（偏好高端智能）
- user2 - 李娜（偏好性价比）
- user3 - 王明（偏好厨房电器）
- user4 - 刘洋（偏好影音娱乐）
- user5 - 陈静（偏好智能家居）

### 商家账号（密码：123456）
- haier - 海尔官方旗舰店

---

## 📝 版权信息

© 2026 基于 LightGBM 的智能家电推荐与销售系统
