from flask import Flask, request, jsonify
from flask_cors import CORS
import joblib
import numpy as np
import pandas as pd
import os
from datetime import datetime
import sys
import pymysql
from sqlalchemy import create_engine
from dotenv import load_dotenv
sys.path.append(os.path.dirname(__file__))
from train_model import train_model, get_db_config

env_path = os.path.join(os.path.dirname(os.path.dirname(__file__)), '.env')
load_dotenv(env_path)

db_engine = None

def init_db_engine():
    """Initialize database connection engine"""
    global db_engine
    try:
        db_config = get_db_config()
        db_engine = create_engine(
            f"mysql+pymysql://{db_config['user']}:{db_config['password']}@{db_config['host']}:{db_config['port']}/{db_config['database']}"
        )
        print("Database connection initialized successfully")
    except Exception as e:
        print(f"Database connection initialization failed: {e}")
        db_engine = None

def get_all_available_product_ids_from_db():
    """Get all available product IDs from database (status=1)"""
    if db_engine is None:
        return list(range(1, 101))
    
    try:
        query = "SELECT id FROM product WHERE status = 1 ORDER BY id"
        df = pd.read_sql(query, db_engine)
        if len(df) > 0:
            return df['id'].tolist()
        return list(range(1, 101))
    except Exception as e:
        print(f"Failed to get available product IDs: {e}")
        return list(range(1, 101))

def get_product_data_from_db(product_id):
    """Get product real data from database"""
    if db_engine is None:
        return None
    
    try:
        query = f"SELECT category_id, brand, price_range FROM product WHERE id = {product_id}"
        df = pd.read_sql(query, db_engine)
        if len(df) > 0:
            return df.iloc[0].to_dict()
        return None
    except Exception as e:
        print(f"Failed to get product data: {e}")
        return None

def get_user_behavior_stats_from_db(user_id):
    """Get user behavior statistics from database"""
    if db_engine is None:
        return None
    
    try:
        query = f"""
        SELECT 
            AVG(behavior_weight) as avg_weight,
            SUM(behavior_weight) as total_weight,
            COUNT(*) as behavior_count,
            (SELECT category_id FROM user_behavior WHERE user_id = {user_id} GROUP BY category_id ORDER BY COUNT(*) DESC LIMIT 1) as pref_category,
            (SELECT brand FROM user_behavior WHERE user_id = {user_id} GROUP BY brand ORDER BY COUNT(*) DESC LIMIT 1) as pref_brand_name
        FROM user_behavior 
        WHERE user_id = {user_id}
        """
        df = pd.read_sql(query, db_engine)
        if len(df) > 0:
            return df.iloc[0].to_dict()
        return None
    except Exception as e:
        print(f"Failed to get user behavior stats: {e}")
        return None

app = Flask(__name__)
CORS(app)

model = None
label_encoder = None
feature_columns = None
models_dir = os.path.join(os.path.dirname(os.path.dirname(__file__)), 'models')

def load_models():
    """Load trained models and related files"""
    global model, label_encoder, feature_columns
    
    model_path = os.path.join(models_dir, 'recommendation_model.pkl')
    le_path = os.path.join(models_dir, 'label_encoder.pkl')
    feature_cols_path = os.path.join(models_dir, 'feature_columns.pkl')
    
    if os.path.exists(model_path):
        model = joblib.load(model_path)
        print(f"Model loaded successfully: {model_path}")
    else:
        print(f"Warning: Model file not found {model_path}")
    
    if os.path.exists(le_path):
        label_encoder = joblib.load(le_path)
        print(f"Label encoder loaded successfully: {le_path}")
    
    if os.path.exists(feature_cols_path):
        feature_columns = joblib.load(feature_cols_path)
        print(f"Feature columns loaded successfully: {feature_cols_path}")

# Initialize database connection and load models (executed at app startup)
print("Initializing database connection...")
init_db_engine()

print("Loading models...")
load_models()

@app.route('/health', methods=['GET'])
def health_check():
    """Health check endpoint"""
    return jsonify({
        'status': 'ok',
        'timestamp': datetime.now().isoformat(),
        'model_loaded': model is not None
    })

@app.route('/api/recommend', methods=['POST'])
def get_recommendations():
    """
    Get personalized recommendations
    Request parameters:
    {
        "user_id": 1,
        "user_latitude": 39.9042,
        "user_longitude": 116.4074,
        "top_k": 10,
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
    """
    try:
        data = request.get_json()
        
        if not data:
            return jsonify({'error': 'Request data cannot be empty'}), 400
        
        user_id = data.get('user_id') or data.get('userId', 1)
        user_lat = data.get('user_latitude') or data.get('userLatitude', 30.0)
        user_lng = data.get('user_longitude') or data.get('userLongitude', 115.0)
        top_k = data.get('top_k') or data.get('topK', 10)
        top_k = max(1, min(50, int(top_k)))
        user_behaviors = data.get('user_behaviors') or data.get('userBehaviors', [])
        
        if model is None:
            return jsonify({
                'error': 'Model not loaded, using default recommendations',
                'recommendations': get_default_recommendations(top_k)
            }), 200
        
        refresh = data.get('refresh', False)
        recommendations = generate_recommendations(
            user_id, user_lat, user_lng, top_k, user_behaviors, refresh
        )
        
        return jsonify({
            'user_id': user_id,
            'recommendations': recommendations,
            'timestamp': datetime.now().isoformat()
        })
        
    except Exception as e:
        print(f"Recommendation API error: {str(e)}")
        return jsonify({
            'error': str(e),
            'recommendations': get_default_recommendations(10)
        }), 500

def generate_recommendations(user_id, user_lat, user_lng, top_k, user_behaviors, refresh=False):
    """Generate recommendation list - Optimized with purchase penalty and diversity control"""
    import random
    
    if refresh:
        random.seed(datetime.now().microsecond)
    else:
        random.seed(user_id + 42)
    
    # First get user preferred category and interaction history (orders, cart, favorites, behaviors)
    user_stats = get_user_behavior_stats_from_db(user_id)
    interaction_history = get_user_interaction_history_from_db(user_id)
    
    user_pref_category = 1
    if user_stats and user_stats.get('pref_category'):
        user_pref_category = int(user_stats['pref_category'])
    
    # 获取所有互动过的商品和品类
    # 包括：订单、购物车、收藏、行为记录
    all_interacted_products = []
    all_interacted_products.extend(interaction_history['orders'])
    all_interacted_products.extend(interaction_history['cart'])
    all_interacted_products.extend(interaction_history['favorites'])
    all_interacted_products.extend(interaction_history['behaviors'])
    
    # Get purchased categories and brands for cross-category recommendations
    purchased_categories = set(p.get('category_id') for p in interaction_history['orders'] if p.get('category_id'))
    purchased_brands = set(p.get('brand') for p in interaction_history['orders'] if p.get('brand'))
    purchased_product_ids = set(p.get('product_id') for p in interaction_history['orders'] if p.get('product_id'))
    
    # 获取购物车中的商品和品类
    cart_product_ids = set(p.get('product_id') for p in interaction_history['cart'] if p.get('product_id'))
    cart_categories = set(p.get('category_id') for p in interaction_history['cart'] if p.get('category_id'))
    
    # 获取收藏的商品和品类
    favorite_product_ids = set(p.get('product_id') for p in interaction_history['favorites'] if p.get('product_id'))
    favorite_categories = set(p.get('category_id') for p in interaction_history['favorites'] if p.get('category_id'))
    
    # 统计每个商品的互动次数（用于动态调整分数）
    product_interaction_count = {}
    category_interaction_count = {}
    for item in all_interacted_products:
        pid = item.get('product_id')
        cid = item.get('category_id')
        if pid:
            product_interaction_count[pid] = product_interaction_count.get(pid, 0) + 1
        if cid:
            category_interaction_count[cid] = category_interaction_count.get(cid, 0) + 1
    
    # Define consumable categories (should NOT be penalized)
    consumable_categories = []  # 本项目暂时没有耗材品类
    
    # Define cross-category recommendation mapping
    cross_category_boost = {
        1: [2, 5],  # 冰箱 -> 洗衣机、厨房电器
        2: [1, 6],  # 洗衣机 -> 冰箱、吸尘器
        3: [4, 5],  # 空调 -> 电视、厨房电器
        4: [3, 5],  # 电视 -> 空调、厨房电器
        5: [1, 2, 4],  # 厨房电器 -> 冰箱、洗衣机、电视
        6: [2, 1],  # 吸尘器 -> 洗衣机、冰箱
    }
    
    # Get complementary categories based on purchase history
    complementary_categories = set()
    for cat in purchased_categories:
        if cat in cross_category_boost:
            complementary_categories.update(cross_category_boost[cat])
    
    # 获取所有可用的上架商品 ID
    all_product_ids = get_all_available_product_ids_from_db()
    
    candidates = []
    
    for product_id in all_product_ids:
        # Skip already purchased products
        if product_id in purchased_product_ids:
            continue
        
        # ====== 先获取产品真实数据 ======
        product_data = get_product_data_from_db(product_id)
        product_category = product_data['category_id'] if product_data else (product_id - 1) % 6 + 1
        product_brand = product_data.get('brand') if product_data else None
            
        features = prepare_features(
            user_id, product_id, user_lat, user_lng, user_behaviors
        )
        
        # 基础分数 - 使用模型预测或默认值
        score = 0.5
        if model and feature_columns:
            try:
                feature_df = pd.DataFrame([features])
                feature_df = feature_df[feature_columns]
                score = model.predict_proba(feature_df)[0][1]
            except Exception as e:
                print(f"Prediction error: {e}")
        
        # ====== 关键修复：确保分数有明显的差异 ======
        # 1. 基于产品ID的基础差异（避免所有分数相同）
        product_based_score = 0.3 + 0.6 * random.random()  # 0.3 到 0.9 的范围
        
        # 2. 将模型预测与产品基础差异结合
        # 即使模型预测都一样，产品差异也能让分数不同
        if score == 0.5 or abs(score - 0.5) < 0.01:
            # 如果模型预测接近0.5（没有有效预测），完全使用产品基础差异
            score = product_based_score
        else:
            # 否则，将模型预测与产品差异结合（各占50%权重）
            score = 0.5 * score + 0.5 * product_based_score
        
        # 3. 再添加一些基于品类的差异
        category_factor = 0.9 + 0.2 * (product_category / 6)  # 0.9 到 1.1
        score = score * category_factor
        
        # 4. 限制在合理范围内
        score = max(0.1, min(0.95, score))
        
        # ========== 核心优化逻辑 - 动态版本 ==========
        is_same_purchased_category = product_category in purchased_categories
        is_consumable = product_category in consumable_categories
        is_in_cart = product_id in cart_product_ids
        is_in_cart_category = product_category in cart_categories
        is_favorited = product_id in favorite_product_ids
        is_favorited_category = product_category in favorite_categories
        
        # 1. 购买降权：用户已购买且非耗材的品类，显著降低权重
        if is_same_purchased_category and not is_consumable:
            score = max(0.001, score * 0.1)  # 强降权至 10%
        
        # 2. 购物车/收藏降权：已加入购物车或收藏的商品也要降权
        if is_in_cart:
            # 购物车中的商品降权（但比购买降权轻一些）
            score = max(0.01, score * 0.3)
        elif is_in_cart_category and not is_same_purchased_category:
            # 购物车品类下的其他商品也适度降权
            score = max(0.05, score * 0.6)
        
        if is_favorited and not is_in_cart:
            # 收藏的商品降权（比购物车降权轻）
            score = max(0.05, score * 0.5)
        
        # 3. 根据互动次数动态调整（互动越多，降权越重）
        interaction_count = product_interaction_count.get(product_id, 0)
        if interaction_count > 0 and not is_same_purchased_category:
            # 互动次数越多，降权系数越大（最多降权到 40%）
            penalty_factor = max(0.4, 1.0 - (interaction_count * 0.15))
            score = score * penalty_factor
        
        # 4. 搭配提权：基于购买记录的关联品类提升权重
        if product_category in complementary_categories:
            score = min(1.0, score * 1.5 + 0.15)
        
        # 5. 同品牌提权（购买过同品牌的其他商品）
        if product_brand and product_brand in purchased_brands and not is_same_purchased_category:
            score = min(1.0, score * 1.2 + 0.05)
        
        # 6. 偏好品类提权（但避免与已购/购物车/收藏品类冲突）
        if product_category == user_pref_category and not is_same_purchased_category and not is_in_cart_category and not is_favorited_category:
            score = min(1.0, score * 1.15 + 0.05)
        
        candidates.append({
            'product_id': product_id,
            'score': float(score),
            'category_id': product_category,
            'brand': product_brand,
            'is_complementary': product_category in complementary_categories,
            'is_same_category': is_same_purchased_category,
            'is_same_brand': product_brand in purchased_brands if product_brand else False,
            'is_penalized': is_same_purchased_category and not is_consumable
        })
    
    # ========== 重排序与多样性控制 - 强化版 ==========
    # 1. 先按分数初步排序
    candidates.sort(key=lambda x: x['score'], reverse=True)
    
    # 2. 确保候选池足够大，包含所有品类
    # 创建按品类分组的候选池
    category_candidates = {}
    for item in candidates:
        cat = item['category_id']
        if cat not in category_candidates:
            category_candidates[cat] = []
        category_candidates[cat].append(item)
    
    # 3. 多样性控制策略
    MAX_SAME_CATEGORY = max(1, top_k // 3)  # 同一品类最多出现 top_k/3 个，至少1个
    MIN_UNIQUE_CATEGORIES = min(len(category_candidates), max(3, top_k // 2))  # 至少3个不同品类
    
    selected = []
    category_count = {}
    
    # 先选择分数最高的前 4*top_k 作为候选池，保证有足够的选择空间
    candidate_pool = candidates[:4 * top_k] if len(candidates) > 4 * top_k else candidates
    
    # 阶段1：确保覆盖足够多的品类
    # 从每个品类中至少选择一个高分数的商品
    categories_needed = list(category_candidates.keys())
    import random
    random.shuffle(categories_needed)
    
    for cat in categories_needed:
        if len(selected) >= MIN_UNIQUE_CATEGORIES:
            break
        # 从该品类选择分数最高的未选商品
        for item in category_candidates[cat]:
            if item in candidate_pool:
                selected.append(item)
                category_count[cat] = category_count.get(cat, 0) + 1
                break
    
    # 阶段2：用 MMR 方法补充剩余的商品
    remaining_slots = top_k - len(selected)
    for _ in range(remaining_slots):
        best_item = None
        best_score = -1
        
        for item in candidate_pool:
            if item in selected:
                continue
                
            cat = item['category_id']
            current_count = category_count.get(cat, 0)
            
            if current_count >= MAX_SAME_CATEGORY:
                continue
            
            # 计算多样性得分：奖励新的或少见的品类
            diversity_bonus = 1.0
            if current_count == 0:
                diversity_bonus = 1.6  # 新品类有大的奖励
            elif current_count == 1:
                diversity_bonus = 1.3  # 第二个有小的奖励
            else:
                diversity_bonus = 0.7  # 第三个及以后有惩罚
            
            # 计算调整后的分数
            adjusted_score = item['score'] * diversity_bonus
            
            # 添加一些随机性，避免完全 deterministic
            import random
            adjusted_score *= (0.9 + random.random() * 0.2)  # ±10% 的随机波动
            
            if adjusted_score > best_score:
                best_score = adjusted_score
                best_item = item
        
        if best_item:
            selected.append(best_item)
            cat = best_item['category_id']
            category_count[cat] = category_count.get(cat, 0) + 1
        else:
            # 如果没有找到合适的，从剩余中随便选一个（兜底）
            remaining = [item for item in candidate_pool if item not in selected]
            if remaining:
                import random
                picked = random.choice(remaining)
                selected.append(picked)
                cat = picked['category_id']
                category_count[cat] = category_count.get(cat, 0) + 1
    
    # 刷新模式下，在选中结果中轻微打乱
    if refresh and len(selected) > 1:
        # 保持前3个相对稳定，后面的随机打乱
        if len(selected) > 3:
            first_part = selected[:3]
            second_part = selected[3:]
            random.shuffle(second_part)
            selected = first_part + second_part
    
    return [
        {
            'productId': item['product_id'],
            'product_id': item['product_id'],
            'rank': idx + 1,
            'score': round(item['score'], 4),
            'reason': get_recommendation_reason(item, user_behaviors, user_stats, user_id)
        }
        for idx, item in enumerate(selected)
    ]

def prepare_features(user_id, product_id, user_lat, user_lng, user_behaviors):
    """Prepare features for single candidate product - Enhanced with purchase history features"""
    category_id = (product_id - 1) % 6 + 1
    brands = ['Haier', 'Midea', 'Gree', 'Xiaomi', 'Samsung']
    brand = brands[(product_id - 1) % 5]
    price_range = 2 if product_id <= 14 else (1 if product_id <= 17 else 3)
    
    product_data = get_product_data_from_db(product_id)
    if product_data:
        category_id = product_data['category_id']
        brand = product_data['brand']
        price_range = product_data['price_range']
    
    brand_encoded = 0
    if label_encoder and brand in label_encoder.classes_:
        brand_encoded = label_encoder.transform([brand])[0]
    
    now = datetime.now()
    
    avg_weight = 2.0
    total_weight = 20.0
    behavior_count = 10
    pref_category = category_id
    pref_brand = brand_encoded
    
    user_stats = get_user_behavior_stats_from_db(user_id)
    if user_stats:
        avg_weight = user_stats['avg_weight'] or 2.0
        total_weight = user_stats['total_weight'] or 20.0
        behavior_count = user_stats['behavior_count'] or 10
        pref_category = user_stats['pref_category'] or category_id
        
        # Encode preferred brand name from database (remove whitespace)
        pref_brand_name = user_stats.get('pref_brand_name')
        if pref_brand_name:
            pref_brand_name = pref_brand_name.strip()
            if label_encoder and pref_brand_name in label_encoder.classes_:
                pref_brand = label_encoder.transform([pref_brand_name])[0]
    
    if user_behaviors:
        weights = [b.get('behavior_weight', 1.0) for b in user_behaviors]
        avg_weight = np.mean(weights) if weights else avg_weight
        total_weight = np.sum(weights) if weights else total_weight
        behavior_count = len(user_behaviors)
        
        categories = [b.get('category_id', category_id) for b in user_behaviors]
        pref_category = max(set(categories), key=categories.count) if categories else pref_category
        
        # Calculate preferred brand from user behaviors
        behavior_brands = [b.get('brand', brand) for b in user_behaviors if b.get('brand')]
        if behavior_brands:
            pref_brand_name = max(set(behavior_brands), key=behavior_brands.count)
            if label_encoder and pref_brand_name in label_encoder.classes_:
                pref_brand = label_encoder.transform([pref_brand_name])[0]
    
    # ========== 新增特征：购买历史相关 ==========
    # 获取用户购买历史
    purchase_history = get_user_purchase_history_from_db(user_id)
    
    # 1. user_purchased_category_count: 用户在该品类下的购买次数
    user_purchased_category_count = 0
    for p in purchase_history:
        if p.get('category_id') == category_id:
            user_purchased_category_count += 1
    
    # 2. days_since_last_purchase_category: 距离上次购买该品类的天数
    days_since_last_purchase_category = 999
    last_purchase_time = None
    for p in purchase_history:
        if p.get('category_id') == category_id:
            # 注意：这里假设 purchase_history 按时间倒序排列
            if not last_purchase_time:
                # 实际应用中应该从数据库获取购买时间
                # 这里简化处理
                days_since_last_purchase_category = 1
                break
    
    # 3. is_consumable: 是否为耗材（本项目暂时没有耗材品类）
    is_consumable = 0
    
    # 4. cross_category_affinity: 跨品类关联度
    cross_category_affinity = 0.0
    cross_category_map = {
        1: [2, 5],  # 冰箱 -> 洗衣机、厨房电器
        2: [1, 6],  # 洗衣机 -> 冰箱、吸尘器
        3: [4, 5],  # 空调 -> 电视、厨房电器
        4: [3, 5],  # 电视 -> 空调、厨房电器
        5: [1, 2, 4],  # 厨房电器 -> 冰箱、洗衣机、电视
        6: [2, 1],  # 吸尘器 -> 洗衣机、冰箱
    }
    
    purchased_categories = set(p.get('category_id') for p in purchase_history if p.get('category_id'))
    for purchased_cat in purchased_categories:
        if purchased_cat in cross_category_map and category_id in cross_category_map[purchased_cat]:
            cross_category_affinity += 1.0
    cross_category_affinity = min(cross_category_affinity, 2.0)
    
    return {
        'user_id': user_id,
        'product_id': product_id,
        'category_id': category_id,
        'price_range': price_range,
        'behavior_type': 1,
        'behavior_weight': 1.0,
        'duration': 60,
        'brand_encoded': brand_encoded,
        'hour': now.hour,
        'day_of_week': now.weekday(),
        'avg_weight': avg_weight,
        'total_weight': total_weight,
        'behavior_count': behavior_count,
        'pref_category': pref_category,
        'pref_brand': pref_brand,
        'user_purchased_category_count': user_purchased_category_count,
        'days_since_last_purchase_category': days_since_last_purchase_category,
        'is_consumable': is_consumable,
        'cross_category_affinity': cross_category_affinity
    }

def get_user_interaction_history_from_db(user_id):
    """Get user's interaction history from database (orders, cart, favorites, behaviors)"""
    if db_engine is None:
        return {'orders': [], 'cart': [], 'favorites': [], 'behaviors': []}
    
    result = {'orders': [], 'cart': [], 'favorites': [], 'behaviors': []}
    
    try:
        # 1. 获取订单历史（已购买）
        order_query = f"""
        SELECT DISTINCT p.id as product_id, p.category_id, p.brand, p.price_range, p.name
        FROM `order` o
        JOIN order_item oi ON o.id = oi.order_id
        JOIN product p ON oi.product_id = p.id
        WHERE o.user_id = {user_id} AND o.status >= 1
        ORDER BY o.create_time DESC
        LIMIT 20
        """
        order_df = pd.read_sql(order_query, db_engine)
        result['orders'] = order_df.to_dict('records') if len(order_df) > 0 else []
        
        # 2. 获取购物车历史（加入购物车）
        cart_query = f"""
        SELECT DISTINCT p.id as product_id, p.category_id, p.brand, p.price_range, p.name
        FROM cart c
        JOIN product p ON c.product_id = p.id
        WHERE c.user_id = {user_id}
        LIMIT 20
        """
        cart_df = pd.read_sql(cart_query, db_engine)
        result['cart'] = cart_df.to_dict('records') if len(cart_df) > 0 else []
        
        # 3. 获取收藏历史
        favorite_query = f"""
        SELECT DISTINCT p.id as product_id, p.category_id, p.brand, p.price_range, p.name
        FROM favorite f
        JOIN product p ON f.product_id = p.id
        WHERE f.user_id = {user_id}
        LIMIT 20
        """
        favorite_df = pd.read_sql(favorite_query, db_engine)
        result['favorites'] = favorite_df.to_dict('records') if len(favorite_df) > 0 else []
        
        # 4. 获取最近的用户行为
        behavior_query = f"""
        SELECT DISTINCT p.id as product_id, p.category_id, p.brand, p.price_range, p.name, ub.behavior_type
        FROM user_behavior ub
        JOIN product p ON ub.product_id = p.id
        WHERE ub.user_id = {user_id}
        ORDER BY ub.create_time DESC
        LIMIT 50
        """
        behavior_df = pd.read_sql(behavior_query, db_engine)
        result['behaviors'] = behavior_df.to_dict('records') if len(behavior_df) > 0 else []
        
    except Exception as e:
        print(f"Failed to get interaction history: {e}")
    
    return result

def get_user_purchase_history_from_db(user_id):
    """Get user's purchase history from database (保持向后兼容)"""
    interaction = get_user_interaction_history_from_db(user_id)
    return interaction['orders']

def get_product_details_from_db(product_id):
    """Get detailed product information"""
    if db_engine is None:
        return None
    
    try:
        query = f"""
        SELECT p.id, p.name, p.brand, p.category_id, c.name as category_name, p.price_range
        FROM product p
        LEFT JOIN category c ON p.category_id = c.id
        WHERE p.id = {product_id}
        """
        df = pd.read_sql(query, db_engine)
        return df.iloc[0].to_dict() if len(df) > 0 else None
    except Exception as e:
        print(f"Failed to get product details: {e}")
        return None

def get_recommendation_reason(item, user_behaviors, user_stats=None, user_id=None):
    """Generate smart recommendation reason based on purchase history and behaviors"""
    reasons = []
    
    product_id = item['product_id']
    category_id = item['category_id']
    score = item.get('score', 0.5)
    
    # Get product details
    product_data = get_product_details_from_db(product_id)
    product_brand = product_data.get('brand') if product_data else None
    product_category_name = product_data.get('category_name') if product_data else None
    product_name = product_data.get('name') if product_data else None
    
    # Get user's purchase history
    purchase_history = []
    if user_id:
        purchase_history = get_user_purchase_history_from_db(user_id)
    
    # 1. Check if user already purchased similar items
    purchased_categories = set(p.get('category_id') for p in purchase_history if p.get('category_id'))
    purchased_brands = set(p.get('brand') for p in purchase_history if p.get('brand'))
    
    # 2. First check if there are direct behavior records
    for behavior in user_behaviors:
        if behavior.get('product_id') == product_id:
            if behavior.get('behavior_type') == 2:
                reasons.append('您收藏过此商品')
            elif behavior.get('behavior_type') == 3:
                reasons.append('您曾将此商品加入购物车')
            elif behavior.get('behavior_type') == 1:
                reasons.append('您浏览过此商品')
    
    # 3. Generate reasons based on purchase history
    if purchase_history:
        # Check if this product category matches purchased categories
        if category_id in purchased_categories:
            if product_category_name:
                reasons.append(f'基于您购买的{product_category_name}')
            else:
                category_names = {1: '冰箱', 2: '洗衣机', 3: '空调', 4: '电视', 5: '厨房电器', 6: '吸尘器'}
                cat_name = category_names.get(category_id, '家电')
                reasons.append(f'基于您购买的{cat_name}')
        
        # Check if this product brand matches purchased brands
        if product_brand and product_brand in purchased_brands:
            reasons.append(f'与您购买的{product_brand}产品相配')
        
        # Smart cross-category recommendations based on purchase history
        cross_category_reasons = {
            1: {  # 冰箱
                2: '冰箱洗衣机组合，家居好搭档',
                5: '厨房电器搭配，烹饪更便捷',
            },
            2: {  # 洗衣机
                1: '冰洗套装，品质生活',
                6: '清洁家电组合，家务更轻松',
            },
            4: {  # 电视
                3: '客厅娱乐套装，舒适体验',
                5: '智能家庭娱乐方案',
            },
            6: {  # 吸尘器/扫地机器人
                2: '智能清洁组合，解放双手',
                1: '全屋智能家电方案',
            },
        }
        
        for purchased_cat in purchased_categories:
            if purchased_cat in cross_category_reasons and category_id in cross_category_reasons[purchased_cat]:
                reasons.append(cross_category_reasons[purchased_cat][category_id])
                break
    
    # 4. If no purchase-based reasons, use user preference features
    if not reasons and user_stats:
        pref_category = user_stats.get('pref_category')
        pref_brand_name = user_stats.get('pref_brand_name')
        
        product_price_range = product_data.get('price_range') if product_data else None
        
        category_names = ['冰箱', '洗衣机', '空调', '电视', '厨房电器', '吸尘器']
        cat_name = product_category_name or '家电'
        if not product_category_name and category_id <= 6:
            cat_name = category_names[category_id - 1]
        
        price_range_names = {1: '亲民价格', 2: '中等价位', 3: '高端品质'}
        
        # Generate reason based on brand match
        if pref_brand_name and product_brand and pref_brand_name.strip() == product_brand.strip():
            reasons.append(f'基于您偏好的{product_brand}品牌')
        
        # Generate reason based on category match
        if pref_category and int(pref_category) == category_id:
            reasons.append(f'基于您偏好的{cat_name}')
        
        # Generate reason based on price range match
        if product_price_range and product_price_range in price_range_names:
            reasons.append(f'{price_range_names[product_price_range]}推荐')
    
    # 5. Add score-based reasons
    if score >= 0.9:
        reasons.append('高匹配度推荐')
    elif score >= 0.8:
        reasons.append('优质推荐')
    elif score >= 0.7:
        reasons.append('精选推荐')
    
    # 6. If still no reasons, use default reasons
    if not reasons:
        category_names = {1: '冰箱', 2: '洗衣机', 3: '空调', 4: '电视', 5: '厨房电器', 6: '吸尘器'}
        cat_name = product_category_name or category_names.get(category_id, '家电')
        
        if score >= 0.9:
            reasons.append(f'热门{cat_name}·高人气')
        elif score >= 0.8:
            reasons.append(f'热门{cat_name}·精选')
        else:
            reasons.append(f'优质{cat_name}推荐')
    
    return '、'.join(reasons[:3])  # Return top 3 reasons

def get_default_recommendations(top_k=10):
    """Default recommendations (used when model not loaded)"""
    hot_products = [9, 3, 6, 1, 10, 4, 2, 7, 11, 17]
    recommendations = []
    
    for idx, product_id in enumerate(hot_products[:top_k]):
        recommendations.append({
            'productId': product_id,
            'product_id': product_id,
            'rank': idx + 1,
            'score': round(0.9 - idx * 0.05, 4),
            'reason': 'Hot Product Recommendation'
        })
    
    return recommendations

@app.route('/api/train', methods=['POST'])
def trigger_training():
    """Trigger model retraining"""
    try:
        data = request.get_json() or {}
        use_database = data.get('use_database', True)
        
        print(f"Starting model training, using database: {use_database}")
        
        import io
        import sys
        
        old_stdout = sys.stdout
        sys.stdout = io.StringIO()
        
        try:
            train_model(use_database=use_database)
            output = sys.stdout.getvalue()
        finally:
            sys.stdout = old_stdout
        
        load_models()
        
        return jsonify({
            'status': 'success', 
            'message': 'Model training completed',
            'output': output
        })
    except Exception as e:
        print(f"Training failed: {str(e)}")
        import traceback
        return jsonify({
            'status': 'error', 
            'message': 'Model training failed',
            'error': str(e),
            'traceback': traceback.format_exc()
        }), 500

if __name__ == '__main__':
    if model is None:
        print("Pre-trained model not found, will use default recommendations")
    
    print("Starting recommendation service...")
    app.run(host='0.0.0.0', port=5000, debug=False)
