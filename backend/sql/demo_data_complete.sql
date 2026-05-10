-- ==========================================
-- SmartHome V2.0 Test Data Initialization Script
-- ==========================================

USE appliance_recommend;

-- ==========================================
-- 1. User Data
-- ==========================================
INSERT INTO `user` (username, password, nickname, phone, email, avatar, address, latitude, longitude, age, gender, consumption_level, status) VALUES
('user1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'Zhang Wei', '13800138001', 'zhangwei@example.com', 'https://api.dicebear.com/7.x/avataaars/svg?seed=user1', 'Beijing Chaoyang', 39.9042, 116.4074, 28, 1, 3, 1),
('user2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'Li Na', '13800138002', 'lina@example.com', 'https://api.dicebear.com/7.x/avataaars/svg?seed=user2', 'Shanghai Pudong', 31.2304, 121.4737, 25, 2, 1, 1),
('user3', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'Wang Ming', '13800138003', 'wangming@example.com', 'https://api.dicebear.com/7.x/avataaars/svg?seed=user3', 'Guangzhou Tianhe', 23.1291, 113.2644, 32, 1, 2, 1),
('user4', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'Liu Yang', '13800138004', 'liuyang@example.com', 'https://api.dicebear.com/7.x/avataaars/svg?seed=user4', 'Shenzhen Nanshan', 22.5431, 114.0579, 27, 1, 2, 1),
('user5', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'Chen Jing', '13800138005', 'chenjing@example.com', 'https://api.dicebear.com/7.x/avataaars/svg?seed=user5', 'Hangzhou Xihu', 30.2741, 120.1551, 30, 2, 3, 1);

-- ==========================================
-- 2. Merchant Data
-- ==========================================
INSERT INTO `merchant` (username, password, name, phone, email, logo, address, latitude, longitude, description, status) VALUES
('haier', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'Haier Official Store', '4006999999', 'haier@example.com', 'https://img12.360buyimg.com/n1/jfs/t1/100001/1/1/100000/5e6f1a00N12345678/abc12345.png', 'Qingdao Laoshan', 36.0671, 120.3826, 'Haier Group official store', 1);

-- ==========================================
-- 3. Category Data
-- ==========================================
INSERT INTO `category` (name, icon, sort, status) VALUES
('Refrigerator', 'https://api.iconify.design/mdi:fridge-industrial.svg', 1, 1),
('Washing Machine', 'https://api.iconify.design/mdi:washing-machine.svg', 2, 1),
('Air Conditioner', 'https://api.iconify.design/mdi:air-conditioner.svg', 3, 1),
('TV', 'https://api.iconify.design/mdi:television.svg', 4, 1),
('Kitchen Appliance', 'https://api.iconify.design/mdi:stove.svg', 5, 1),
('Vacuum Cleaner', 'https://api.iconify.design/mdi:robot-vacuum.svg', 6, 1);

-- ==========================================
-- 4. Product Data (84 Products - Complete &amp; Valid)
-- ==========================================
INSERT INTO `product` (merchant_id, category_id, name, brand, price, original_price, stock, sales, image, description, specs, price_range, status) VALUES
-- Refrigerators (17)
(1, 1, 'Haier BCD-520WGHSSEDC9 520L', 'Haier', 3999.00, 4999.00, 100, 256, 'https://img14.360buyimg.com/n1/jfs/t1/190001/1/1/200000/65e0f1a0Nabcdef12.jpg', 'Haier 520L French door refrigerator', '{"capacity":"520L","cooling":"frost-free","efficiency":"1"}', 2, 1),
(1, 1, 'Midea BCD-450WKPZM(E) 450L', 'Midea', 3299.00, 3999.00, 80, 189, 'https://img14.360buyimg.com/n1/jfs/t1/190002/1/1/200000/65e0f1a0Nabcdef13.jpg', 'Midea 450L cross door refrigerator', '{"capacity":"450L","cooling":"frost-free","efficiency":"1"}', 2, 1),
(1, 1, 'Haier BCD-600WGHSSEDC9 600L', 'Haier', 5999.00, 6999.00, 40, 78, 'https://img14.360buyimg.com/n1/jfs/t1/190017/1/1/200000/65e0f1a0Nabcdef28.jpg', 'Haier 600L large capacity', '{"capacity":"600L","cooling":"frost-free","efficiency":"1"}', 3, 1),
(1, 1, 'Casarte BCD-551WDCPU1 551L', 'Casarte', 8999.00, 10999.00, 25, 45, 'https://img14.360buyimg.com/n1/jfs/t1/190018/1/1/200000/65e0f1a0Nabcdef29.jpg', 'Casarte premium refrigerator', '{"capacity":"551L","cooling":"frost-free","efficiency":"1"}', 3, 1),
(1, 1, 'Haier BCD-218WGHC3E9G1U1 218L', 'Haier', 1899.00, 2199.00, 150, 342, 'https://img14.360buyimg.com/n1/jfs/t1/190021/1/1/200000/65e0f1a0Nabcdef32.jpg', 'Haier 218L 3-door', '{"capacity":"218L","cooling":"frost-free","efficiency":"2"}', 1, 1),
(1, 1, 'Haier BCD-328WGHC3E7G1U1 328L', 'Haier', 2999.00, 3499.00, 90, 198, 'https://img14.360buyimg.com/n1/jfs/t1/190022/1/1/200000/65e0f1a0Nabcdef33.jpg', 'Haier 328L French door', '{"capacity":"328L","cooling":"frost-free","efficiency":"1"}', 2, 1),
(1, 1, 'Midea BCD-541WKPZM(E) 541L', 'Midea', 3799.00, 4299.00, 85, 223, 'https://img14.360buyimg.com/n1/jfs/t1/190023/1/1/200000/65e0f1a0Nabcdef34.jpg', 'Midea 541L French door', '{"capacity":"541L","cooling":"frost-free","efficiency":"1"}', 2, 1),
(1, 1, 'Midea BCD-258WTPZM(E) 258L', 'Midea', 2299.00, 2699.00, 120, 287, 'https://img14.360buyimg.com/n1/jfs/t1/190024/1/1/200000/65e0f1a0Nabcdef35.jpg', 'Midea 258L 3-door', '{"capacity":"258L","cooling":"frost-free","efficiency":"1"}', 1, 1),
(1, 1, 'Ronshen BCD-529WD11HP 529L', 'Ronshen', 3499.00, 3999.00, 75, 167, 'https://img14.360buyimg.com/n1/jfs/t1/190025/1/1/200000/65e0f1a0Nabcdef36.jpg', 'Ronshen 529L French door', '{"capacity":"529L","cooling":"frost-free","efficiency":"1"}', 2, 1),
(1, 1, 'Ronshen BCD-325WD16MPA 325L', 'Ronshen', 2799.00, 3299.00, 95, 201, 'https://img14.360buyimg.com/n1/jfs/t1/190026/1/1/200000/65e0f1a0Nabcdef37.jpg', 'Ronshen 325L French door', '{"capacity":"325L","cooling":"frost-free","efficiency":"1"}', 2, 1),
(1, 1, 'Siemens KA92NV66TI 610L', 'Siemens', 8999.00, 10999.00, 35, 78, 'https://img14.360buyimg.com/n1/jfs/t1/190027/1/1/200000/65e0f1a0Nabcdef38.jpg', 'Siemens 610L French door', '{"capacity":"610L","cooling":"frost-free","efficiency":"1"}', 3, 1),
(1, 1, 'Siemens KG28NV290C 274L', 'Siemens', 4999.00, 5999.00, 55, 134, 'https://img14.360buyimg.com/n1/jfs/t1/190028/1/1/200000/65e0f1a0Nabcdef39.jpg', 'Siemens 274L 3-door', '{"capacity":"274L","cooling":"mixed","efficiency":"1"}', 3, 1),
(1, 1, 'Haier BCD-470WGHSSEDC9 470L', 'Haier', 4299.00, 5199.00, 70, 156, 'https://img14.360buyimg.com/n1/jfs/t1/190080/1/1/200000/65e0f1a0Nabcdef80.jpg', 'Haier 470L cross door', '{"capacity":"470L","cooling":"frost-free","efficiency":"1"}', 2, 1),
(1, 1, 'Midea BCD-606WKPZM(E) 606L', 'Midea', 4599.00, 5399.00, 60, 134, 'https://img14.360buyimg.com/n1/jfs/t1/190081/1/1/200000/65e0f1a0Nabcdef81.jpg', 'Midea 606L French door', '{"capacity":"606L","cooling":"frost-free","efficiency":"1"}', 2, 1),
(1, 1, 'Haier BCD-309WMCO 309L', 'Haier', 2199.00, 2599.00, 100, 234, 'https://img14.360buyimg.com/n1/jfs/t1/190082/1/1/200000/65e0f1a0Nabcdef82.jpg', 'Haier 309L 2-door', '{"capacity":"309L","cooling":"frost-free","efficiency":"2"}', 1, 1),
(1, 1, 'Ronshen BCD-452WD12FP 452L', 'Ronshen', 3299.00, 3999.00, 80, 178, 'https://img14.360buyimg.com/n1/jfs/t1/190083/1/1/200000/65e0f1a0Nabcdef83.jpg', 'Ronshen 452L cross door', '{"capacity":"452L","cooling":"frost-free","efficiency":"1"}', 2, 1),
(1, 1, 'Midea BCD-318WTPZM(E) 318L', 'Midea', 2799.00, 3299.00, 90, 212, 'https://img14.360buyimg.com/n1/jfs/t1/190084/1/1/200000/65e0f1a0Nabcdef84.jpg', 'Midea 318L French door', '{"capacity":"318L","cooling":"frost-free","efficiency":"1"}', 2, 1),

-- Washing Machines (16)
(1, 2, 'Haier EG100MAX5S 10kg Front Load', 'Haier', 2599.00, 2999.00, 120, 312, 'https://img14.360buyimg.com/n1/jfs/t1/190003/1/1/200000/65e0f1a0Nabcdef14.jpg', 'Haier 10kg front load washer', '{"capacity":"10kg","motor":"BLDC","efficiency":"1"}', 2, 1),
(1, 2, 'Midea MG100V11D 10kg Front Load', 'Midea', 1999.00, 2399.00, 150, 428, 'https://img14.360buyimg.com/n1/jfs/t1/190004/1/1/200000/65e0f1a0Nabcdef15.jpg', 'Midea 10kg front load washer', '{"capacity":"10kg","motor":"BLDC","efficiency":"1"}', 1, 1),
(1, 2, 'Haier EG100PRO6S 10kg Washer Dryer', 'Haier', 3599.00, 4199.00, 85, 245, 'https://img14.360buyimg.com/n1/jfs/t1/190029/1/1/200000/65e0f1a0Nabcdef40.jpg', 'Haier 10kg washer dryer combo', '{"capacity":"10kg","motor":"BLDC","washer-dryer":"yes","efficiency":"1"}', 2, 1),
(1, 2, 'Haier XQG100-HBMAX5S 10kg Washer Dryer', 'Haier', 3299.00, 3799.00, 95, 278, 'https://img14.360buyimg.com/n1/jfs/t1/190030/1/1/200000/65e0f1a0Nabcdef41.jpg', 'Haier 10kg washer dryer combo', '{"capacity":"10kg","motor":"BLDC","washer-dryer":"yes","efficiency":"1"}', 2, 1),
(1, 2, 'Midea MD100AIR1PLUS 10kg Washer Dryer', 'Midea', 3099.00, 3599.00, 100, 298, 'https://img14.360buyimg.com/n1/jfs/t1/190031/1/1/200000/65e0f1a0Nabcdef42.jpg', 'Midea 10kg washer dryer combo', '{"capacity":"10kg","motor":"Toshiba Direct Drive","washer-dryer":"yes","efficiency":"1"}', 2, 1),
(1, 2, 'Midea MG100V33WY 10kg Front Load', 'Midea', 1799.00, 2199.00, 130, 356, 'https://img14.360buyimg.com/n1/jfs/t1/190032/1/1/200000/65e0f1a0Nabcdef43.jpg', 'Midea 10kg front load washer', '{"capacity":"10kg","motor":"BLDC","efficiency":"1"}', 1, 1),
(1, 2, 'LittleSwan TG100V868WMADY 10kg Front Load', 'LittleSwan', 2499.00, 2999.00, 110, 276, 'https://img14.360buyimg.com/n1/jfs/t1/190033/1/1/200000/65e0f1a0Nabcdef44.jpg', 'LittleSwan 10kg front load washer', '{"capacity":"10kg","motor":"BLDC","efficiency":"1"}', 2, 1),
(1, 2, 'LittleSwan TG100PM01T 10kg Washer Dryer', 'LittleSwan', 3399.00, 3899.00, 80, 223, 'https://img14.360buyimg.com/n1/jfs/t1/190034/1/1/200000/65e0f1a0Nabcdef45.jpg', 'LittleSwan 10kg washer dryer combo', '{"capacity":"10kg","motor":"BLDC","washer-dryer":"yes","efficiency":"1"}', 2, 1),
(1, 2, 'Siemens WM12N2C80W 9kg Front Load', 'Siemens', 3999.00, 4599.00, 55, 145, 'https://img14.360buyimg.com/n1/jfs/t1/190035/1/1/200000/65e0f1a0Nabcdef46.jpg', 'Siemens 9kg front load washer', '{"capacity":"9kg","motor":"BLDC","efficiency":"1"}', 3, 1),
(1, 2, 'Siemens WD14U5680W 10kg Washer Dryer', 'Siemens', 6999.00, 7999.00, 35, 87, 'https://img14.360buyimg.com/n1/jfs/t1/190036/1/1/200000/65e0f1a0Nabcdef47.jpg', 'Siemens 10kg washer dryer combo', '{"capacity":"10kg","motor":"BLDC","washer-dryer":"yes","efficiency":"1"}', 3, 1),
(1, 2, 'Haier EG90MAX5S 9kg Front Load', 'Haier', 2299.00, 2699.00, 110, 289, 'https://img14.360buyimg.com/n1/jfs/t1/190085/1/1/200000/65e0f1a0Nabcdef85.jpg', 'Haier 9kg front load washer', '{"capacity":"9kg","motor":"BLDC","efficiency":"1"}', 2, 1),
(1, 2, 'Midea MG90V11D 9kg Front Load', 'Midea', 1799.00, 2199.00, 140, 378, 'https://img14.360buyimg.com/n1/jfs/t1/190086/1/1/200000/65e0f1a0Nabcdef86.jpg', 'Midea 9kg front load washer', '{"capacity":"9kg","motor":"BLDC","efficiency":"1"}', 1, 1),
(1, 2, 'Haier EG100HBMAX5S 10kg Washer Dryer', 'Haier', 3399.00, 3899.00, 90, 256, 'https://img14.360buyimg.com/n1/jfs/t1/190087/1/1/200000/65e0f1a0Nabcdef87.jpg', 'Haier 10kg washer dryer combo', '{"capacity":"10kg","motor":"BLDC","washer-dryer":"yes","efficiency":"1"}', 2, 1),
(1, 2, 'Midea MD100V11D 10kg Washer Dryer', 'Midea', 2899.00, 3399.00, 95, 278, 'https://img14.360buyimg.com/n1/jfs/t1/190088/1/1/200000/65e0f1a0Nabcdef88.jpg', 'Midea 10kg washer dryer combo', '{"capacity":"10kg","motor":"BLDC","washer-dryer":"yes","efficiency":"1"}', 2, 1),
(1, 2, 'LittleSwan TG90V868WMADY 9kg Front Load', 'LittleSwan', 2299.00, 2699.00, 105, 267, 'https://img14.360buyimg.com/n1/jfs/t1/190089/1/1/200000/65e0f1a0Nabcdef89.jpg', 'LittleSwan 9kg front load washer', '{"capacity":"9kg","motor":"BLDC","efficiency":"1"}', 2, 1),
(1, 2, 'LittleSwan TG90PM01T 9kg Washer Dryer', 'LittleSwan', 3199.00, 3699.00, 85, 234, 'https://img14.360buyimg.com/n1/jfs/t1/190090/1/1/200000/65e0f1a0Nabcdef90.jpg', 'LittleSwan 9kg washer dryer combo', '{"capacity":"9kg","motor":"BLDC","washer-dryer":"yes","efficiency":"1"}', 2, 1),

-- Air Conditioners (17)
(1, 3, 'Gree KFR-35GW/NhGc1B 1.5HP', 'Gree', 3199.00, 3599.00, 90, 287, 'https://img14.360buyimg.com/n1/jfs/t1/190005/1/1/200000/65e0f1a0Nabcdef16.jpg', 'Gree 1.5HP air conditioner', '{"capacity":"1.5HP","efficiency":"1","type":"inverter"}', 2, 1),
(1, 3, 'Gree KFR-26GW/NhAa1BAj 1HP', 'Gree', 2599.00, 2999.00, 100, 245, 'https://img14.360buyimg.com/n1/jfs/t1/190006/1/1/200000/65e0f1a0Nabcdef17.jpg', 'Gree 1HP air conditioner', '{"capacity":"1HP","efficiency":"1","type":"inverter"}', 2, 1),
(1, 3, 'Gree KFR-72LW/NhAc1BGj 3HP Floor Standing', 'Gree', 7999.00, 8999.00, 30, 56, 'https://img14.360buyimg.com/n1/jfs/t1/190019/1/1/200000/65e0f1a0Nabcdef30.jpg', 'Gree 3HP floor standing AC', '{"capacity":"3HP","efficiency":"1","type":"floor-standing"}', 3, 1),
(1, 3, 'Gree KFR-26GW/NhGc1B 1HP', 'Gree', 2399.00, 2799.00, 120, 345, 'https://img14.360buyimg.com/n1/jfs/t1/190037/1/1/200000/65e0f1a0Nabcdef48.jpg', 'Gree 1HP air conditioner', '{"capacity":"1HP","efficiency":"1","type":"inverter"}', 1, 1),
(1, 3, 'Gree KFR-50GW/NhIe3BAj 2HP', 'Gree', 4599.00, 5199.00, 65, 167, 'https://img14.360buyimg.com/n1/jfs/t1/190038/1/1/200000/65e0f1a0Nabcdef49.jpg', 'Gree 2HP air conditioner', '{"capacity":"2HP","efficiency":"1","type":"inverter"}', 3, 1),
(1, 3, 'Gree KFR-72LW/NhGm1BAj 3HP Floor Standing', 'Gree', 7299.00, 8199.00, 45, 123, 'https://img14.360buyimg.com/n1/jfs/t1/190039/1/1/200000/65e0f1a0Nabcdef50.jpg', 'Gree 3HP floor standing AC', '{"capacity":"3HP","efficiency":"1","type":"floor-standing"}', 3, 1),
(1, 3, 'Midea KFR-26GW/N8XHC1 1HP', 'Midea', 2099.00, 2499.00, 130, 389, 'https://img14.360buyimg.com/n1/jfs/t1/190040/1/1/200000/65e0f1a0Nabcdef51.jpg', 'Midea 1HP air conditioner', '{"capacity":"1HP","efficiency":"1","type":"inverter"}', 1, 1),
(1, 3, 'Midea KFR-35GW/N8XHC1 1.5HP', 'Midea', 2699.00, 3199.00, 100, 312, 'https://img14.360buyimg.com/n1/jfs/t1/190041/1/1/200000/65e0f1a0Nabcdef52.jpg', 'Midea 1.5HP air conditioner', '{"capacity":"1.5HP","efficiency":"1","type":"inverter"}', 2, 1),
(1, 3, 'Midea KFR-51LW/N8XHA1 2HP Floor Standing', 'Midea', 5299.00, 5999.00, 70, 198, 'https://img14.360buyimg.com/n1/jfs/t1/190042/1/1/200000/65e0f1a0Nabcdef53.jpg', 'Midea 2HP floor standing AC', '{"capacity":"2HP","efficiency":"1","type":"floor-standing"}', 3, 1),
(1, 3, 'Haier KFR-35GW/03JDM81A(B3)U1 1.5HP', 'Haier', 2899.00, 3399.00, 95, 267, 'https://img14.360buyimg.com/n1/jfs/t1/190043/1/1/200000/65e0f1a0Nabcdef54.jpg', 'Haier 1.5HP air conditioner', '{"capacity":"1.5HP","efficiency":"1","type":"inverter"}', 2, 1),
(1, 3, 'Haier KFR-72LW/28KCA81U1 3HP Floor Standing', 'Haier', 6899.00, 7699.00, 50, 134, 'https://img14.360buyimg.com/n1/jfs/t1/190044/1/1/200000/65e0f1a0Nabcdef55.jpg', 'Haier 3HP floor standing AC', '{"capacity":"3HP","efficiency":"1","type":"floor-standing"}', 3, 1),
(1, 3, 'Gree KFR-35GW/NhAa1BAj 1.5HP', 'Gree', 3099.00, 3499.00, 95, 278, 'https://img14.360buyimg.com/n1/jfs/t1/190091/1/1/200000/65e0f1a0Nabcdef91.jpg', 'Gree 1.5HP air conditioner', '{"capacity":"1.5HP","efficiency":"1","type":"inverter"}', 2, 1),
(1, 3, 'Gree KFR-26GW/NhGc1B 1HP', 'Gree', 2299.00, 2699.00, 125, 356, 'https://img14.360buyimg.com/n1/jfs/t1/190092/1/1/200000/65e0f1a0Nabcdef92.jpg', 'Gree 1HP air conditioner', '{"capacity":"1HP","efficiency":"1","type":"inverter"}', 1, 1),
(1, 3, 'Midea KFR-35GW/N8XHB1 1.5HP', 'Midea', 2899.00, 3299.00, 105, 323, 'https://img14.360buyimg.com/n1/jfs/t1/190093/1/1/200000/65e0f1a0Nabcdef93.jpg', 'Midea 1.5HP air conditioner', '{"capacity":"1.5HP","efficiency":"1","type":"inverter"}', 2, 1),
(1, 3, 'Haier KFR-26GW/03JDM81A(B3)U1 1HP', 'Haier', 2599.00, 2999.00, 110, 289, 'https://img14.360buyimg.com/n1/jfs/t1/190094/1/1/200000/65e0f1a0Nabcdef94.jpg', 'Haier 1HP air conditioner', '{"capacity":"1HP","efficiency":"1","type":"inverter"}', 1, 1),
(1, 3, 'Gree KFR-50LW/NhAc1BGj 2HP Floor Standing', 'Gree', 6299.00, 7099.00, 55, 145, 'https://img14.360buyimg.com/n1/jfs/t1/190095/1/1/200000/65e0f1a0Nabcdef95.jpg', 'Gree 2HP floor standing AC', '{"capacity":"2HP","efficiency":"1","type":"floor-standing"}', 3, 1),
(1, 3, 'Midea KFR-72LW/N8XHA1 3HP Floor Standing', 'Midea', 6999.00, 7899.00, 48, 123, 'https://img14.360buyimg.com/n1/jfs/t1/190096/1/1/200000/65e0f1a0Nabcdef96.jpg', 'Midea 3HP floor standing AC', '{"capacity":"3HP","efficiency":"1","type":"floor-standing"}', 3, 1),

-- TVs (18)
(1, 4, 'Xiaomi TV Redmi A65 65" 4K', 'Xiaomi', 1899.00, 2299.00, 70, 534, 'https://img14.360buyimg.com/n1/jfs/t1/190007/1/1/200000/65e0f1a0Nabcdef18.jpg', 'Xiaomi Redmi A65 65-inch 4K TV', '{"size":"65-inch","resolution":"4K","panel":"LED"}', 1, 1),
(1, 4, 'Xiaomi TV ES Pro 55" 120Hz', 'Xiaomi', 2999.00, 3499.00, 60, 198, 'https://img14.360buyimg.com/n1/jfs/t1/190008/1/1/200000/65e0f1a0Nabcdef19.jpg', 'Xiaomi ES Pro 55-inch 120Hz TV', '{"size":"55-inch","resolution":"4K","refresh-rate":"120Hz"}', 2, 1),
(1, 4, 'Samsung QA65QN900C 65" Neo QLED 8K', 'Samsung', 12999.00, 15999.00, 20, 45, 'https://img14.360buyimg.com/n1/jfs/t1/190009/1/1/200000/65e0f1a0Nabcdef20.jpg', 'Samsung 65-inch Neo QLED 8K TV', '{"size":"65-inch","resolution":"8K","panel":"QLED"}', 3, 1),
(1, 4, 'Samsung UA55CU8000JXXZ 55" 4K', 'Samsung', 3599.00, 4299.00, 40, 123, 'https://img14.360buyimg.com/n1/jfs/t1/190010/1/1/200000/65e0f1a0Nabcdef21.jpg', 'Samsung 55-inch 4K Smart TV', '{"size":"55-inch","resolution":"4K","panel":"LED"}', 2, 1),
(1, 4, 'LG OLED55C3PCA 55" OLED evo', 'LG', 8999.00, 10999.00, 25, 67, 'https://img14.360buyimg.com/n1/jfs/t1/190011/1/1/200000/65e0f1a0Nabcdef22.jpg', 'LG 55-inch OLED evo TV', '{"size":"55-inch","resolution":"4K","panel":"OLED"}', 3, 1),
(1, 4, 'Samsung QA75QN900C 75" Neo QLED 8K', 'Samsung', 19999.00, 24999.00, 15, 23, 'https://img14.360buyimg.com/n1/jfs/t1/190020/1/1/200000/65e0f1a0Nabcdef31.jpg', 'Samsung 75-inch Neo QLED 8K TV', '{"size":"75-inch","resolution":"8K","panel":"QLED"}', 3, 1),
(1, 4, 'Xiaomi TV Redmi A55 55" 4K', 'Xiaomi', 1599.00, 1899.00, 95, 423, 'https://img14.360buyimg.com/n1/jfs/t1/190045/1/1/200000/65e0f1a0Nabcdef56.jpg', 'Xiaomi Redmi A55 55-inch 4K TV', '{"size":"55-inch","resolution":"4K","panel":"LED"}', 1, 1),
(1, 4, 'Xiaomi TV Master 65" OLED', 'Xiaomi', 12999.00, 14999.00, 35, 89, 'https://img14.360buyimg.com/n1/jfs/t1/190046/1/1/200000/65e0f1a0Nabcdef57.jpg', 'Xiaomi Master 65-inch OLED TV', '{"size":"65-inch","resolution":"4K","panel":"OLED","refresh-rate":"120Hz"}', 3, 1),
(1, 4, 'Samsung UA65CU7000JXXZ 65" 4K', 'Samsung', 2999.00, 3599.00, 75, 201, 'https://img14.360buyimg.com/n1/jfs/t1/190047/1/1/200000/65e0f1a0Nabcdef58.jpg', 'Samsung 65-inch 4K Smart TV', '{"size":"65-inch","resolution":"4K","panel":"LED"}', 2, 1),
(1, 4, 'Samsung QA55QN85C 55" Neo QLED', 'Samsung', 8999.00, 10999.00, 40, 102, 'https://img14.360buyimg.com/n1/jfs/t1/190048/1/1/200000/65e0f1a0Nabcdef59.jpg', 'Samsung 55-inch Neo QLED TV', '{"size":"55-inch","resolution":"4K","panel":"QLED"}', 3, 1),
(1, 4, 'LG OLED42C3PCA 42" OLED evo', 'LG', 5999.00, 6999.00, 55, 134, 'https://img14.360buyimg.com/n1/jfs/t1/190049/1/1/200000/65e0f1a0Nabcdef60.jpg', 'LG 42-inch OLED evo TV', '{"size":"42-inch","resolution":"4K","panel":"OLED","refresh-rate":"120Hz"}', 3, 1),
(1, 4, 'LG OLED65C3PCA 65" OLED evo', 'LG', 10999.00, 12999.00, 30, 78, 'https://img14.360buyimg.com/n1/jfs/t1/190050/1/1/200000/65e0f1a0Nabcdef61.jpg', 'LG 65-inch OLED evo TV', '{"size":"65-inch","resolution":"4K","panel":"OLED"}', 3, 1),
(1, 4, 'Hisense 65E3H 65" 4K', 'Hisense', 2299.00, 2799.00, 80, 234, 'https://img14.360buyimg.com/n1/jfs/t1/190051/1/1/200000/65e0f1a0Nabcdef62.jpg', 'Hisense 65-inch 4K TV', '{"size":"65-inch","resolution":"4K","panel":"LED"}', 1, 1),
(1, 4, 'Hisense 85E7H 85" ULED', 'Hisense', 6999.00, 7999.00, 35, 98, 'https://img14.360buyimg.com/n1/jfs/t1/190052/1/1/200000/65e0f1a0Nabcdef63.jpg', 'Hisense 85-inch ULED TV', '{"size":"85-inch","resolution":"4K","panel":"ULED","refresh-rate":"144Hz"}', 3, 1),
(1, 4, 'Xiaomi TV Redmi A75 75" 4K', 'Xiaomi', 2899.00, 3399.00, 65, 189, 'https://img14.360buyimg.com/n1/jfs/t1/190097/1/1/200000/65e0f1a0Nabcdef97.jpg', 'Xiaomi Redmi A75 75-inch 4K TV', '{"size":"75-inch","resolution":"4K","panel":"LED"}', 2, 1),
(1, 4, 'Xiaomi TV ES 65" 4K', 'Xiaomi', 3499.00, 3999.00, 55, 156, 'https://img14.360buyimg.com/n1/jfs/t1/190098/1/1/200000/65e0f1a0Nabcdef98.jpg', 'Xiaomi ES 65-inch 4K TV', '{"size":"65-inch","resolution":"4K","panel":"LED"}', 2, 1),
(1, 4, 'Samsung UA75CU8000JXXZ 75" 4K', 'Samsung', 4599.00, 5399.00, 50, 134, 'https://img14.360buyimg.com/n1/jfs/t1/190099/1/1/200000/65e0f1a0Nabcdef99.jpg', 'Samsung 75-inch 4K Smart TV', '{"size":"75-inch","resolution":"4K","panel":"LED"}', 2, 1),
(1, 4, 'Hisense 55E3H 55" 4K', 'Hisense', 1899.00, 2299.00, 85, 245, 'https://img14.360buyimg.com/n1/jfs/t1/190100/1/1/200000/65e0f1a0Nabcdef100.jpg', 'Hisense 55-inch 4K TV', '{"size":"55-inch","resolution":"4K","panel":"LED"}', 1, 1),

-- Kitchen Appliances (16)
(1, 5, 'Haier C21-HR3 Steam Oven', 'Haier', 3499.00, 4299.00, 50, 156, 'https://img14.360buyimg.com/n1/jfs/t1/190012/1/1/200000/65e0f1a0Nabcdef23.jpg', 'Haier built-in steam oven', '{"type":"built-in","function":"steam-oven","capacity":"58L"}', 2, 1),
(1, 5, 'Midea TQN36TTZ-58 Steam Oven', 'Midea', 2999.00, 3599.00, 65, 189, 'https://img14.360buyimg.com/n1/jfs/t1/190013/1/1/200000/65e0f1a0Nabcdef24.jpg', 'Midea built-in steam oven', '{"type":"built-in","function":"steam-oven","capacity":"58L"}', 2, 1),
(1, 5, 'Gree GDF-40X60Ca Rice Cooker 4L', 'Gree', 599.00, 799.00, 200, 456, 'https://img14.360buyimg.com/n1/jfs/t1/190014/1/1/200000/65e0f1a0Nabcdef25.jpg', 'Gree rice cooker 4L', '{"type":"rice-cooker","capacity":"4L","heating":"IH"}', 1, 1),
(1, 5, 'Haier C21-H3M Steamer', 'Haier', 2499.00, 2999.00, 70, 189, 'https://img14.360buyimg.com/n1/jfs/t1/190053/1/1/200000/65e0f1a0Nabcdef64.jpg', 'Haier built-in steamer', '{"type":"built-in","function":"steamer","capacity":"40L"}', 2, 1),
(1, 5, 'Haier C33 Oven', 'Haier', 2999.00, 3499.00, 65, 167, 'https://img14.360buyimg.com/n1/jfs/t1/190054/1/1/200000/65e0f1a0Nabcdef65.jpg', 'Haier built-in oven', '{"type":"built-in","function":"oven","capacity":"70L"}', 2, 1),
(1, 5, 'Midea PG2311W Microwave Oven', 'Midea', 1999.00, 2399.00, 90, 245, 'https://img14.360buyimg.com/n1/jfs/t1/190055/1/1/200000/65e0f1a0Nabcdef66.jpg', 'Midea microwave steam oven', '{"type":"countertop","function":"microwave-steam","capacity":"23L"}', 1, 1),
(1, 5, 'Midea TQN34FBJ-SA Steam Oven', 'Midea', 3599.00, 4199.00, 55, 145, 'https://img14.360buyimg.com/n1/jfs/t1/190056/1/1/200000/65e0f1a0Nabcdef67.jpg', 'Midea built-in steam oven', '{"type":"built-in","function":"steam-oven","capacity":"34L"}', 2, 1),
(1, 5, 'Gree GDF-3019D Rice Cooker 3L', 'Gree', 399.00, 499.00, 150, 412, 'https://img14.360buyimg.com/n1/jfs/t1/190057/1/1/200000/65e0f1a0Nabcdef68.jpg', 'Gree rice cooker 3L', '{"type":"rice-cooker","capacity":"3L","heating":"standard"}', 1, 1),
(1, 5, 'Gree GDF-5025C Rice Cooker 5L', 'Gree', 499.00, 599.00, 130, 356, 'https://img14.360buyimg.com/n1/jfs/t1/190058/1/1/200000/65e0f1a0Nabcdef69.jpg', 'Gree rice cooker 5L', '{"type":"rice-cooker","capacity":"5L","heating":"standard"}', 1, 1),
(1, 5, 'Xiaomi Mijia Smart Rice Cooker IH 3L', 'Xiaomi', 599.00, 699.00, 120, 378, 'https://img14.360buyimg.com/n1/jfs/t1/190059/1/1/200000/65e0f1a0Nabcdef70.jpg', 'Xiaomi smart rice cooker IH 3L', '{"type":"rice-cooker","capacity":"3L","heating":"IH","smart":"yes"}', 1, 1),
(1, 5, 'Xiaomi Mijia Smart Blender', 'Xiaomi', 899.00, 1099.00, 100, 267, 'https://img14.360buyimg.com/n1/jfs/t1/190060/1/1/200000/65e0f1a0Nabcdef71.jpg', 'Xiaomi smart blender', '{"type":"blender","capacity":"1.75L","smart":"yes"}', 1, 1),
(1, 5, 'Haier Rice Cooker 4L IH', 'Haier', 499.00, 599.00, 140, 312, 'https://img14.360buyimg.com/n1/jfs/t1/190101/1/1/200000/65e0f1a0Nabcdef101.jpg', 'Haier rice cooker 4L IH', '{"type":"rice-cooker","capacity":"4L","heating":"IH"}', 1, 1),
(1, 5, 'Midea Rice Cooker 5L IH', 'Midea', 599.00, 699.00, 135, 298, 'https://img14.360buyimg.com/n1/jfs/t1/190102/1/1/200000/65e0f1a0Nabcdef102.jpg', 'Midea rice cooker 5L IH', '{"type":"rice-cooker","capacity":"5L","heating":"IH"}', 1, 1),
(1, 5, 'SUPOR Rice Cooker 4L IH', 'SUPOR', 399.00, 499.00, 145, 334, 'https://img14.360buyimg.com/n1/jfs/t1/190103/1/1/200000/65e0f1a0Nabcdef103.jpg', 'SUPOR rice cooker 4L IH', '{"type":"rice-cooker","capacity":"4L","heating":"IH"}', 1, 1),
(1, 5, 'Joyoung Blender 1.75L', 'Joyoung', 799.00, 999.00, 110, 256, 'https://img14.360buyimg.com/n1/jfs/t1/190104/1/1/200000/65e0f1a0Nabcdef104.jpg', 'Joyoung blender', '{"type":"blender","capacity":"1.75L"}', 1, 1),
(1, 5, 'Bear Health Pot 1.8L', 'Bear', 199.00, 299.00, 200, 567, 'https://img14.360buyimg.com/n1/jfs/t1/190105/1/1/200000/65e0f1a0Nabcdef105.jpg', 'Bear health pot', '{"type":"health-pot","capacity":"1.8L"}', 1, 1),

-- Vacuum Cleaners (16)
(1, 6, 'Xiaomi Robot Vacuum 2S', 'Xiaomi', 1799.00, 2199.00, 80, 324, 'https://img14.360buyimg.com/n1/jfs/t1/190015/1/1/200000/65e0f1a0Nabcdef26.jpg', 'Xiaomi robot vacuum 2S with mop', '{"navigation":"laser","function":"vacuum-mop","battery":"150min"}', 1, 1),
(1, 6, 'Midea Robot Vacuum i5 Young', 'Midea', 1299.00, 1599.00, 100, 289, 'https://img14.360buyimg.com/n1/jfs/t1/190016/1/1/200000/65e0f1a0Nabcdef27.jpg', 'Midea i5 Young robot vacuum', '{"navigation":"visual","function":"vacuum-mop","battery":"120min"}', 1, 1),
(1, 6, 'Xiaomi Robot Vacuum 1S', 'Xiaomi', 1299.00, 1599.00, 95, 289, 'https://img14.360buyimg.com/n1/jfs/t1/190061/1/1/200000/65e0f1a0Nabcdef72.jpg', 'Xiaomi robot vacuum 1S laser navigation', '{"navigation":"laser","function":"vacuum-mop","battery":"150min"}', 1, 1),
(1, 6, 'Xiaomi Robot Vacuum 3', 'Xiaomi', 1999.00, 2299.00, 80, 234, 'https://img14.360buyimg.com/n1/jfs/t1/190062/1/1/200000/65e0f1a0Nabcdef73.jpg', 'Xiaomi robot vacuum 3 with LDS laser', '{"navigation":"LDS-laser","function":"vacuum-mop","battery":"180min"}', 2, 1),
(1, 6, 'Roborock G10 Self-Cleaning', 'Roborock', 3999.00, 4599.00, 60, 167, 'https://img14.360buyimg.com/n1/jfs/t1/190063/1/1/200000/65e0f1a0Nabcdef74.jpg', 'Roborock G10 self-cleaning robot', '{"navigation":"LDS-laser","function":"self-cleaning","battery":"150min"}', 3, 1),
(1, 6, 'Roborock G20 Self-Cleaning', 'Roborock', 4999.00, 5699.00, 45, 123, 'https://img14.360buyimg.com/n1/jfs/t1/190064/1/1/200000/65e0f1a0Nabcdef75.jpg', 'Roborock G20 self-cleaning robot', '{"navigation":"AI+laser","function":"self-cleaning","battery":"180min"}', 3, 1),
(1, 6, 'Haier ZB401G Handheld Vacuum', 'Haier', 699.00, 899.00, 100, 278, 'https://img14.360buyimg.com/n1/jfs/t1/190065/1/1/200000/65e0f1a0Nabcdef76.jpg', 'Haier handheld wireless vacuum', '{"type":"handheld","suction":"20000Pa","battery":"45min"}', 1, 1),
(1, 6, 'Haier T20 Robot Vacuum', 'Haier', 1499.00, 1799.00, 75, 189, 'https://img14.360buyimg.com/n1/jfs/t1/190066/1/1/200000/65e0f1a0Nabcdef77.jpg', 'Haier T20 robot vacuum', '{"navigation":"laser","function":"vacuum-mop","battery":"120min"}', 2, 1),
(1, 6, 'Midea M7 Robot Vacuum', 'Midea', 1599.00, 1899.00, 70, 198, 'https://img14.360buyimg.com/n1/jfs/t1/190067/1/1/200000/65e0f1a0Nabcdef78.jpg', 'Midea M7 robot vacuum', '{"navigation":"laser","function":"vacuum-mop","battery":"150min"}', 2, 1),
(1, 6, 'Midea K50 Robot Vacuum', 'Midea', 999.00, 1299.00, 95, 256, 'https://img14.360buyimg.com/n1/jfs/t1/190068/1/1/200000/65e0f1a0Nabcdef79.jpg', 'Midea K50 robot vacuum', '{"navigation":"visual","function":"vacuum-mop","battery":"120min"}', 1, 1),
(1, 6, 'Ecovacs T10 TURBO Self-Cleaning', 'Ecovacs', 4299.00, 4999.00, 50, 167, 'https://img14.360buyimg.com/n1/jfs/t1/190069/1/1/200000/65e0f1a0Nabcdef80.jpg', 'Ecovacs T10 TURBO with AI voice', '{"navigation":"AI","function":"self-cleaning","battery":"180min"}', 3, 1),
(1, 6, 'Narwal J3 Robot Vacuum', 'Narwal', 3999.00, 4599.00, 55, 189, 'https://img14.360buyimg.com/n1/jfs/t1/190070/1/1/200000/65e0f1a0Nabcdef81.jpg', 'Narwal J3 with auto water change', '{"navigation":"laser","function":"self-cleaning","battery":"180min"}', 3, 1),
(1, 6, 'Midea P6 Handheld Vacuum', 'Midea', 1199.00, 1499.00, 110, 312, 'https://img14.360buyimg.com/n1/jfs/t1/190071/1/1/200000/65e0f1a0Nabcdef82.jpg', 'Midea P6 handheld vacuum', '{"type":"handheld","suction":"25000Pa","battery":"60min"}', 1, 1),
(1, 6, 'Haier T30 Robot Vacuum', 'Haier', 1999.00, 2299.00, 80, 234, 'https://img14.360buyimg.com/n1/jfs/t1/190106/1/1/200000/65e0f1a0Nabcdef106.jpg', 'Haier T30 robot vacuum', '{"navigation":"laser","function":"vacuum-mop","battery":"150min"}', 2, 1),
(1, 6, 'Roborock T7S Plus', 'Roborock', 2999.00, 3499.00, 70, 201, 'https://img14.360buyimg.com/n1/jfs/t1/190107/1/1/200000/65e0f1a0Nabcdef107.jpg', 'Roborock T7S Plus robot vacuum', '{"navigation":"laser","function":"vacuum-mop","battery":"150min"}', 3, 1),
(1, 6, 'Ecovacs N8 Robot Vacuum', 'Ecovacs', 1999.00, 2499.00, 85, 245, 'https://img14.360buyimg.com/n1/jfs/t1/190108/1/1/200000/65e0f1a0Nabcdef108.jpg', 'Ecovacs N8 robot vacuum with sterilization', '{"navigation":"laser","function":"vacuum-mop","battery":"150min"}', 2, 1);
