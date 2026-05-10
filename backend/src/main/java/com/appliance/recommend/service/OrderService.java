package com.appliance.recommend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.appliance.recommend.entity.*;
import com.appliance.recommend.mapper.OrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderService extends ServiceImpl<OrderMapper, Order> {

    @Autowired
    private CartService cartService;

    @Autowired
    private OrderItemService orderItemService;

    @Autowired
    private ProductService productService;

    public List<Order> getOrdersByUserId(Long userId) {
        return list(new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .orderByDesc(Order::getCreateTime));
    }

    public List<Order> getOrdersByMerchantId(Long merchantId) {
        return list(new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId)
                .orderByDesc(Order::getCreateTime));
    }

    public List<Order> getAllOrders() {
        return list(new LambdaQueryWrapper<Order>()
                .orderByDesc(Order::getCreateTime));
    }

    @Transactional
    public Order createOrder(Long userId, String address, String phone, String receiver) {
        try {
            List<Cart> cartList = cartService.getCartByUserId(userId);
            System.out.println("获取购物车，用户ID: " + userId + ", 购物车数量: " + (cartList != null ? cartList.size() : 0));
            if (cartList == null || cartList.isEmpty()) {
                System.out.println("购物车为空，用户ID: " + userId);
                return null;
            }

            BigDecimal totalAmount = BigDecimal.ZERO;
            Long merchantId = null;
            
            for (Cart cart : cartList) {
                Product product = productService.getProductById(cart.getProductId());
                System.out.println("处理购物车商品，商品ID: " + cart.getProductId() + ", 商品: " + (product != null ? product.getName() : "null"));
                if (product != null) {
                    if (product.getStock() < cart.getQuantity()) {
                        System.out.println("库存不足，商品ID: " + cart.getProductId() + ", 需求: " + cart.getQuantity() + ", 实际库存: " + product.getStock());
                        return null;
                    }
                    totalAmount = totalAmount.add(product.getPrice().multiply(new BigDecimal(cart.getQuantity())));
                    if (merchantId == null) {
                        merchantId = product.getMerchantId();
                    }
                }
            }

            if (merchantId == null) {
                System.out.println("无法获取商家ID");
                return null;
            }

            Order order = new Order();
            order.setOrderNo(generateOrderNo());
            order.setUserId(userId);
            order.setMerchantId(merchantId);
            order.setTotalAmount(totalAmount);
            order.setPayAmount(totalAmount);
            order.setStatus(0);
            order.setReceiverName(receiver);
            order.setReceiverPhone(phone);
            order.setReceiverAddress(address);
            save(order);
            System.out.println("订单创建成功，订单ID: " + order.getId());

            for (Cart cart : cartList) {
                Product product = productService.getProductById(cart.getProductId());
                if (product != null) {
                    OrderItem orderItem = new OrderItem();
                    orderItem.setOrderId(order.getId());
                    orderItem.setProductId(product.getId());
                    orderItem.setProductName(product.getName());
                    orderItem.setProductImage(product.getImage());
                    orderItem.setPrice(product.getPrice());
                    orderItem.setQuantity(cart.getQuantity());
                    orderItem.setTotalPrice(product.getPrice().multiply(new BigDecimal(cart.getQuantity())));
                    orderItemService.save(orderItem);
                    System.out.println("订单项保存成功，商品ID: " + product.getId());

                    boolean stockDecreased = productService.decreaseStock(product.getId(), cart.getQuantity());
                    System.out.println("库存扣减结果: " + stockDecreased + ", 商品ID: " + product.getId());
                }
            }

            boolean cartCleared = cartService.clearCart(userId);
            System.out.println("购物车清空结果: " + cartCleared);
            return order;
        } catch (Exception e) {
            System.out.println("创建订单异常: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public boolean payOrder(Long orderId) {
        Order order = getById(orderId);
        if (order == null || order.getStatus() != 0) {
            return false;
        }
        order.setStatus(1);
        order.setPayTime(LocalDateTime.now());
        return updateById(order);
    }

    public boolean shipOrder(Long orderId) {
        Order order = getById(orderId);
        if (order == null || order.getStatus() != 1) {
            return false;
        }
        order.setStatus(2);
        order.setShipTime(LocalDateTime.now());
        return updateById(order);
    }

    public boolean completeOrder(Long orderId) {
        Order order = getById(orderId);
        if (order == null || order.getStatus() != 2) {
            return false;
        }
        order.setStatus(3);
        order.setReceiveTime(LocalDateTime.now());
        return updateById(order);
    }

    public boolean requestRefund(Long orderId, String reason) {
        Order order = getById(orderId);
        if (order == null) {
            return false;
        }
        Integer status = order.getStatus();
        if (status != 1 && status != 2 && status != 3) {
            return false;
        }
        order.setStatus(6);
        order.setRefundReason(reason);
        return updateById(order);
    }

    public boolean approveRefund(Long orderId) {
        Order order = getById(orderId);
        if (order == null || order.getStatus() != 6) {
            return false;
        }
        order.setStatus(7);
        return updateById(order);
    }

    public boolean rejectRefund(Long orderId, String reason) {
        Order order = getById(orderId);
        if (order == null || order.getStatus() != 6) {
            return false;
        }
        order.setStatus(8);
        order.setRefundReason(reason != null ? reason : "退款被拒绝：" + order.getRefundReason());
        return updateById(order);
    }

    public boolean cancelOrder(Long orderId) {
        Order order = getById(orderId);
        if (order == null || order.getStatus() != 0) {
            return false;
        }
        order.setStatus(5);
        return updateById(order);
    }

    private String generateOrderNo() {
        return "ORD" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
