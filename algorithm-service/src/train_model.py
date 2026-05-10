import pandas as pd
import numpy as np
import lightgbm as lgb
import joblib
import random
from datetime import datetime, timedelta
from sklearn.model_selection import train_test_split
from sklearn.preprocessing import LabelEncoder
import os
import pymysql
from sqlalchemy import create_engine
from dotenv import load_dotenv

env_path = os.path.join(os.path.dirname(os.path.dirname(__file__)), '.env')
load_dotenv(env_path)

def get_db_config():
    """从环境变量获取数据库配置"""
    return {
        'host': os.getenv('DB_HOST', 'localhost'),
        'port': int(os.getenv('DB_PORT', '3306')),
        'user': os.getenv('DB_USER', 'root'),
        'password': os.getenv('DB_PASSWORD', ''),
        'database': os.getenv('DB_NAME', 'appliance_recommend')
    }

def read_data_from_database():
    """从数据库读取用户行为数据"""
    db_config = get_db_config()
    
    try:
        engine = create_engine(
            f"mysql+pymysql://{db_config['user']}:{db_config['password']}@{db_config['host']}:{db_config['port']}/{db_config['database']}"
        )
        
        query = "SELECT * FROM user_behavior"
        df = pd.read_sql(query, engine)
        
        df['create_time'] = pd.to_datetime(df['create_time'])
        
        df['label'] = 0
        df.loc[df['behavior_type'] == 4, 'label'] = 1
        df.loc[(df['behavior_type'] == 3) & (np.random.rand(len(df)) < 0.5), 'label'] = 1
        df.loc[(df['behavior_type'] == 2) & (np.random.rand(len(df)) < 0.3), 'label'] = 1
        df.loc[(df['behavior_type'] == 1) & (np.random.rand(len(df)) < 0.1), 'label'] = 1
        
        print(f"从数据库成功读取 {len(df)} 条行为记录")
        return df
        
    except Exception as e:
        print(f"从数据库读取数据失败: {e}")
        print("将使用模拟数据...")
        return generate_mock_data()

def generate_mock_data():
    """生成模拟的用户行为数据集"""
    np.random.seed(42)
    random.seed(42)
    
    user_ids = list(range(1, 11))
    product_ids = list(range(1, 21))
    category_ids = list(range(1, 7))
    brands = ['海尔', '美的', '格力', '小米', '三星']
    behavior_types = [1, 2, 3, 4]
    
    data = []
    base_time = datetime.now() - timedelta(days=30)
    
    for _ in range(1000):
        user_id = random.choice(user_ids)
        product_id = random.choice(product_ids)
        category_id = (product_id - 1) % 6 + 1
        brand = brands[(product_id - 1) % 5]
        price_range = 2 if product_id <= 14 else (1 if product_id <= 17 else 3)
        behavior_type = random.choice(behavior_types)
        
        behavior_weight = 1.0
        if behavior_type == 2:
            behavior_weight = 2.0
        elif behavior_type == 3:
            behavior_weight = 3.0
        elif behavior_type == 4:
            behavior_weight = 10.0
        
        duration = random.randint(30, 300) if behavior_type == 1 else None
        user_lat = 30.0 + random.uniform(-10, 10)
        user_lng = 115.0 + random.uniform(-10, 10)
        create_time = base_time + timedelta(days=random.randint(0, 29), hours=random.randint(0, 23))
        
        label = 0
        if behavior_type == 4:
            label = 1
        elif behavior_type == 3 and random.random() < 0.5:
            label = 1
        elif behavior_type == 2 and random.random() < 0.3:
            label = 1
        elif behavior_type == 1 and random.random() < 0.1:
            label = 1
        
        data.append({
            'user_id': user_id,
            'product_id': product_id,
            'category_id': category_id,
            'brand': brand,
            'price_range': price_range,
            'behavior_type': behavior_type,
            'behavior_weight': behavior_weight,
            'duration': duration,
            'user_latitude': user_lat,
            'user_longitude': user_lng,
            'create_time': create_time,
            'label': label
        })
    
    df = pd.DataFrame(data)
    return df

def feature_engineering(df):
    """特征工程 - 增强版，包含购买历史相关特征"""
    df['hour'] = df['create_time'].dt.hour
    df['day_of_week'] = df['create_time'].dt.dayofweek
    
    le_brand = LabelEncoder()
    df['brand_encoded'] = le_brand.fit_transform(df['brand'])
    
    df['duration'] = df['duration'].fillna(0)
    
    # 计算用户在每个品类的购买次数
    purchase_df = df[df['behavior_type'] == 4].copy()
    user_category_purchase = purchase_df.groupby(['user_id', 'category_id']).size().reset_index(name='user_purchased_category_count')
    
    # 计算距离上次购买该品类的天数
    if len(purchase_df) > 0:
        purchase_df_sorted = purchase_df.sort_values(['user_id', 'category_id', 'create_time'])
        purchase_df_sorted['days_since_last_purchase_category'] = (
            purchase_df_sorted.groupby(['user_id', 'category_id'])['create_time']
            .diff().dt.days.fillna(999)
        )
        user_last_purchase = purchase_df_sorted.groupby(['user_id', 'category_id']).last().reset_index()[
            ['user_id', 'category_id', 'days_since_last_purchase_category']
        ]
    else:
        user_last_purchase = pd.DataFrame(columns=['user_id', 'category_id', 'days_since_last_purchase_category'])
    
    # 定义耗材品类（这些品类购买后不应降权）
    consumable_categories = []  # 本项目中暂时没有耗材品类
    df['is_consumable'] = df['category_id'].isin(consumable_categories).astype(int)
    
    # 跨品类关联规则
    cross_category_map = {
        1: [2, 5],  # 冰箱 -> 洗衣机、厨房电器
        2: [1, 6],  # 洗衣机 -> 冰箱、吸尘器
        3: [4, 5],  # 空调 -> 电视、厨房电器
        4: [3, 5],  # 电视 -> 空调、厨房电器
        5: [1, 2, 4],  # 厨房电器 -> 冰箱、洗衣机、电视
        6: [2, 1],  # 吸尘器 -> 洗衣机、冰箱
    }
    
    # 计算用户购买过的品类
    user_purchased_cats = purchase_df.groupby('user_id')['category_id'].unique().reset_index()
    user_purchased_cats.columns = ['user_id', 'purchased_categories']
    
    def calculate_cross_affinity(row):
        if row['user_id'] not in user_purchased_cats['user_id'].values:
            return 0.0
        purchased = user_purchased_cats[user_purchased_cats['user_id'] == row['user_id']]['purchased_categories'].iloc[0]
        affinity = 0.0
        for cat in purchased:
            if cat in cross_category_map and row['category_id'] in cross_category_map[cat]:
                affinity += 1.0
        return min(affinity, 2.0)
    
    df['cross_category_affinity'] = df.apply(calculate_cross_affinity, axis=1)
    
    # 合并购买统计特征
    df = df.merge(user_category_purchase, on=['user_id', 'category_id'], how='left')
    df['user_purchased_category_count'] = df['user_purchased_category_count'].fillna(0)
    
    df = df.merge(user_last_purchase, on=['user_id', 'category_id'], how='left')
    df['days_since_last_purchase_category'] = df['days_since_last_purchase_category'].fillna(999)
    
    # 用户统计特征
    user_features = df.groupby('user_id').agg({
        'behavior_weight': ['mean', 'sum', 'count'],
        'category_id': lambda x: x.mode()[0] if not x.mode().empty else 1,
        'brand_encoded': lambda x: x.mode()[0] if not x.mode().empty else 0
    }).reset_index()
    
    user_features.columns = ['user_id', 'avg_weight', 'total_weight', 'behavior_count', 
                            'pref_category', 'pref_brand']
    
    df = df.merge(user_features, on='user_id', how='left')
    
    feature_cols = [
        'user_id', 'product_id', 'category_id', 'price_range',
        'behavior_type', 'behavior_weight', 'duration',
        'brand_encoded', 'hour', 'day_of_week',
        'avg_weight', 'total_weight', 'behavior_count',
        'pref_category', 'pref_brand',
        'user_purchased_category_count', 'days_since_last_purchase_category',
        'is_consumable', 'cross_category_affinity'
    ]
    
    X = df[feature_cols]
    y = df['label'].astype(int)
    
    return X, y, le_brand

def train_model(use_database=True):
    """训练 LightGBM 推荐模型"""
    if use_database:
        print("正在从数据库读取数据...")
        df = read_data_from_database()
    else:
        print("正在生成模拟数据...")
        df = generate_mock_data()
    
    print("正在进行特征工程...")
    X, y, le_brand = feature_engineering(df)
    
    print("正在划分训练集和测试集...")
    X_train, X_test, y_train, y_test = train_test_split(
        X, y, test_size=0.2, random_state=42
    )
    
    print("正在训练 LightGBM 模型...")
    params = {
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
        'verbose': -1,
        'n_estimators': 200,
        'random_state': 42
    }
    
    model = lgb.LGBMClassifier(**params)
    model.fit(
        X_train, y_train,
        eval_set=[(X_test, y_test)],
        callbacks=[lgb.early_stopping(stopping_rounds=10)]
    )
    
    print("模型训练完成！")
    
    models_dir = os.path.join(os.path.dirname(os.path.dirname(__file__)), 'models')
    os.makedirs(models_dir, exist_ok=True)
    
    model_path = os.path.join(models_dir, 'recommendation_model.pkl')
    joblib.dump(model, model_path)
    print(f"模型已保存至: {model_path}")
    
    le_path = os.path.join(models_dir, 'label_encoder.pkl')
    joblib.dump(le_brand, le_path)
    print(f"标签编码器已保存至: {le_path}")
    
    feature_cols_path = os.path.join(models_dir, 'feature_columns.pkl')
    joblib.dump(X.columns.tolist(), feature_cols_path)
    print(f"特征列名已保存至: {feature_cols_path}")
    
    return model

if __name__ == '__main__':
    train_model()
