# SQL 文件说明

## 文件结构

### 1. schema.sql
**用途**: 数据库表结构定义文件

**包含内容**:
- 13张表的完整定义
- 表结构、字段、索引、外键约束
- 无任何数据插入语句

**使用方法**:
```bash
mysql -u root -p < schema.sql
```

---

### 2. demo_data_complete.sql
**用途**: 答辩演示用测试数据

**包含内容**:
- 5个不同偏好的演示用户账号
- 1个商家账号（海尔官方旗舰店）
- 6个商品分类
- 100个商品（冰箱17个、洗衣机16个、空调17个、电视18个、厨房电器16个、吸尘器16个）

**用户账号说明**:
| 用户名 | 昵称 | 偏好特点 | 消费能力 |
|--------|------|----------|----------|
| user1 | 张伟（偏好高端智能） | 高端智能产品 | 高 |
| user2 | 李娜（偏好性价比） | 高性价比产品 | 低 |
| user3 | 王明（偏好厨房电器） | 厨房电器 | 中 |
| user4 | 刘洋（偏好影音娱乐） | 电视、影音设备 | 中 |
| user5 | 陈静（偏好智能家居） | 智能家居、吸尘器 | 高 |

**商家账号**:
| 用户名 | 商家名称 | 密码 |
|--------|----------|------|
| haier | 海尔官方旗舰店 | 123456 |

**使用方法**:
```bash
mysql -u root -p appliance_recommend < demo_data_complete.sql
```

---

### 3. behavior_data.sql
**用途**: 用户行为数据，用于训练推荐模型

**包含内容**:
- 234条用户行为记录
- 涵盖浏览、收藏、加购、购买等行为类型
- 用于 LightGBM 模型训练数据

**使用方法**:
```bash
mysql -u root -p appliance_recommend < behavior_data.sql
```

---

## 完整初始化流程

### 方式一：使用 init-db.bat（推荐）
直接运行项目根目录下的`init-db.bat`脚本，会自动完成：
1. 创建数据库和表结构
2. 导入演示数据
3. 导入用户行为数据

### 方式二：使用 clean_and_import.bat
清空数据库并重新导入所有数据：
1. 删除现有数据库
2. 重新创建表结构
3. 导入演示数据
4. 导入用户行为数据

### 方式三：手动执行
```bash
# 1. 先创建表结构
mysql -u root -p < schema.sql

# 2. 再导入演示数据
mysql -u root -p appliance_recommend < demo_data_complete.sql

# 3. 最后导入用户行为数据
mysql -u root -p appliance_recommend < behavior_data.sql
```

---

## 数据库表说明

| 表名 | 说明 |
|------|------|
| user | 用户表 |
| merchant | 商家表 |
| category | 商品分类表 |
| product | 商品表 |
| cart | 购物车表 |
| order | 订单表 |
| order_item | 订单明细表 |
| favorite | 收藏表 |
| user_behavior | 用户行为表 |
| review | 评论表 |
| logistics | 物流表 |
| chat_session | 会话表 |
| chat_message | 消息表 |

---

## 注意事项
1. 所有密码均使用BCrypt加密，默认密码为：`123456`
2. 执行前请确保MySQL服务已启动
3. 如遇到字符编码问题，请确保使用`--default-character-set=utf8mb4`参数
4. 商品 status=1 表示上架状态，会被推荐系统纳入候选池
5. 新上架的商品会自动被推荐系统识别（无需重新训练模型）

---

## 数据验证

初始化完成后，可以执行以下SQL验证数据：

```sql
USE appliance_recommend;

-- 查看用户数量
SELECT COUNT(*) as user_count FROM user;

-- 查看商品数量
SELECT COUNT(*) as product_count FROM product;

-- 查看上架商品数量
SELECT COUNT(*) as available_product_count FROM product WHERE status = 1;

-- 查看用户行为数量
SELECT COUNT(*) as behavior_count FROM user_behavior;

-- 查看订单数量
SELECT COUNT(*) as order_count FROM `order`;
```
