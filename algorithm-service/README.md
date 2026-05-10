# 基于 LightGBM 的智能家电推荐系统 - Python 算法服务

## 目录结构
```
algorithm-service/
├── requirements.txt      # Python 依赖
├── README.md            # 本文档
├── .env                 # 环境配置（需从 .env.example 复制）
├── .env.example         # 环境配置示例
├── src/
│   ├── __init__.py
│   ├── train_model.py   # 模型训练脚本
│   └── app.py           # Flask API 服务
└── models/              # 模型文件目录
    ├── recommendation_model.pkl  # 训练好的推荐模型
    ├── label_encoder.pkl         # 品牌标签编码器
    └── feature_columns.pkl       # 特征列列表
```

## 快速开始

### 1. 创建虚拟环境并安装依赖
```bash
cd algorithm-service
python -m venv venv
venv\Scripts\activate
pip install -r requirements.txt
```

### 2. 配置环境变量
复制 .env.example 为 .env，并修改数据库配置：
```
DB_HOST=localhost
DB_PORT=3306
DB_USER=root
DB_PASSWORD=你的MySQL密码
DB_NAME=appliance_recommend
```

### 3. 训练模型（可选，已有预训练模型）
```bash
cd src
python train_model.py
```

### 4. 启动 API 服务
```bash
cd src
python app.py
```
服务将在 http://localhost:5000 启动

## API 接口文档

### 1. 健康检查
```
GET /health
```

**响应示例**:
```json
{
  "status": "ok",
  "timestamp": "2026-03-18T10:00:00",
  "model_loaded": true
}
```

### 2. 获取个性化推荐
```
POST /api/recommend
```

**请求参数**:
```json
{
  "user_id": 1,
  "user_latitude": 39.9042,
  "user_longitude": 116.4074,
  "top_k": 10,
  "refresh": false,
  "user_behaviors": [
    {
      "product_id": 1,
      "category_id": 1,
      "brand": "Haier",
      "price_range": 2,
      "behavior_type": 1,
      "behavior_weight": 1.0,
      "duration": 120
    }
  ]
}
```

**behavior_type 说明**:
- 1: 浏览
- 2: 收藏
- 3: 加购
- 4: 购买

**price_range 说明**:
- 1: 低价 (0-2000)
- 2: 中价 (2000-5000)
- 3: 高价 (5000+)

**响应示例**:
```json
{
  "user_id": 1,
  "recommendations": [
    {
      "productId": 9,
      "product_id": 9,
      "rank": 1,
      "score": 0.8923,
      "reason": "您购买过此商品"
    }
  ],
  "timestamp": "2026-03-18T10:00:00"
}
```

### 3. 触发模型训练
```
POST /api/train
```

**请求参数**:
```json
{
  "use_database": true
}
```

## 推荐算法特性

### 核心优化策略
1. **动态商品池**：从数据库获取所有 status=1 的上架商品
2. **购买降权**：已购买品类（非耗材）显著降低权重
3. **购物车/收藏降权**：已加购或收藏的商品适度降权
4. **搭配提权**：基于购买历史的关联品类提升权重
5. **同品牌提权**：购买过同品牌的其他商品给予额外权重
6. **多样性控制**：MMR 重排序，确保推荐结果的品类多样性

### 候选池处理
- 自动过滤已购买商品
- 只推荐 status=1 的上架商品
- 支持商家新上架商品自动纳入推荐

## 特征工程说明

### 用户特征
- `avg_weight`: 平均行为权重
- `total_weight`: 总行为权重
- `behavior_count`: 行为次数
- `pref_category`: 偏好分类
- `pref_brand`: 偏好品牌

### 商品特征
- `category_id`: 分类 ID
- `brand_encoded`: 品牌编码
- `price_range`: 价格区间

### 上下文特征
- `hour`: 小时
- `day_of_week`: 星期几

### 购买历史特征（新增）
- `user_purchased_category_count`: 用户在该品类下的购买次数
- `days_since_last_purchase_category`: 距离上次购买该品类的天数
- `cross_category_affinity`: 跨品类关联度

## LightGBM 模型参数

```python
{
    'objective': 'binary',
    'metric': 'auc',
    'boosting_type': 'gbdt',
    'num_leaves': 63,
    'learning_rate': 0.03,
    'feature_fraction': 0.85,
    'bagging_fraction': 0.8,
    'bagging_freq': 5,
    'lambda_l1': 0.1,
    'lambda_l2': 0.1,
    'n_estimators': 200
}
```

## 技术栈

- **Web 框架**: Flask
- **机器学习**: LightGBM, Scikit-learn
- **数据处理**: Pandas, NumPy
- **数据库**: MySQL (PyMySQL, SQLAlchemy)
- **序列化**: Joblib

## 注意事项

1. 确保 MySQL 服务已启动
2. 确保数据库中已有商品和用户行为数据
3. 首次运行建议先训练模型或使用预训练模型
4. 新上架的商品会自动纳入推荐候选池（status=1）
