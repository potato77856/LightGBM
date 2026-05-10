package com.appliance.recommend.controller;

import com.appliance.recommend.common.Result;
import com.appliance.recommend.entity.Order;
import com.appliance.recommend.entity.OrderItem;
import com.appliance.recommend.service.OrderService;
import com.appliance.recommend.service.OrderItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderItemService orderItemService;

    @GetMapping("/user/{userId}")
    public Result<List<Order>> getOrdersByUserId(@PathVariable Long userId) {
        return Result.success(orderService.getOrdersByUserId(userId));
    }

    @GetMapping("/merchant/{merchantId}")
    public Result<List<Order>> getOrdersByMerchantId(@PathVariable Long merchantId) {
        return Result.success(orderService.getOrdersByMerchantId(merchantId));
    }

    @GetMapping
    public Result<List<Order>> getAllOrders() {
        return Result.success(orderService.getAllOrders());
    }

    @GetMapping("/{orderId}/items")
    public Result<List<OrderItem>> getOrderItems(@PathVariable Long orderId) {
        return Result.success(orderItemService.getItemsByOrderId(orderId));
    }

    @PostMapping("/create")
    public Result<Order> createOrder(@RequestBody Map<String, Object> params) {
        System.out.println("收到创建订单请求，参数: " + params);
        
        if (params.get("userId") == null) {
            return Result.error("用户ID不能为空");
        }
        if (params.get("address") == null || params.get("address").toString().trim().isEmpty()) {
            return Result.error("收货地址不能为空");
        }
        if (params.get("phone") == null || params.get("phone").toString().trim().isEmpty()) {
            return Result.error("联系电话不能为空");
        }
        if (params.get("receiver") == null || params.get("receiver").toString().trim().isEmpty()) {
            return Result.error("收货人姓名不能为空");
        }
        
        Long userId = Long.valueOf(params.get("userId").toString());
        String address = params.get("address").toString();
        String phone = params.get("phone").toString();
        String receiver = params.get("receiver").toString();
        
        Order order = orderService.createOrder(userId, address, phone, receiver);
        if (order == null) {
            return Result.error("创建订单失败，请检查购物车是否有商品或库存是否充足");
        }
        return Result.success(order);
    }

    @PostMapping("/pay/{orderId}")
    public Result<Boolean> payOrder(@PathVariable Long orderId) {
        boolean success = orderService.payOrder(orderId);
        if (!success) {
            return Result.error("支付失败");
        }
        return Result.success(true);
    }

    @PostMapping("/ship/{orderId}")
    public Result<Boolean> shipOrder(@PathVariable Long orderId) {
        boolean success = orderService.shipOrder(orderId);
        if (!success) {
            return Result.error("发货失败");
        }
        return Result.success(true);
    }

    @PostMapping("/complete/{orderId}")
    public Result<Boolean> completeOrder(@PathVariable Long orderId) {
        boolean success = orderService.completeOrder(orderId);
        if (!success) {
            return Result.error("确认收货失败");
        }
        return Result.success(true);
    }

    @PostMapping("/refund/request/{orderId}")
    public Result<Boolean> requestRefund(@PathVariable Long orderId, @RequestBody Map<String, Object> params) {
        String reason = params.get("reason") != null ? params.get("reason").toString() : "";
        boolean success = orderService.requestRefund(orderId, reason);
        if (!success) {
            return Result.error("退款申请失败");
        }
        return Result.success(true);
    }

    @PostMapping("/refund/approve/{orderId}")
    public Result<Boolean> approveRefund(@PathVariable Long orderId) {
        boolean success = orderService.approveRefund(orderId);
        if (!success) {
            return Result.error("退款审批失败");
        }
        return Result.success(true);
    }

    @PostMapping("/refund/reject/{orderId}")
    public Result<Boolean> rejectRefund(@PathVariable Long orderId, @RequestBody Map<String, Object> params) {
        String reason = params.get("reason") != null ? params.get("reason").toString() : "";
        boolean success = orderService.rejectRefund(orderId, reason);
        if (!success) {
            return Result.error("拒绝退款失败");
        }
        return Result.success(true);
    }

    @PostMapping("/cancel/{orderId}")
    public Result<Boolean> cancelOrder(@PathVariable Long orderId) {
        boolean success = orderService.cancelOrder(orderId);
        if (!success) {
            return Result.error("取消订单失败");
        }
        return Result.success(true);
    }
}
