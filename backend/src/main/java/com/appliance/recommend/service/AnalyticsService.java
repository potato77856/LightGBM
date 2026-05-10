package com.appliance.recommend.service;

import com.appliance.recommend.entity.Order;
import com.appliance.recommend.entity.OrderItem;
import com.appliance.recommend.entity.Product;
import com.appliance.recommend.mapper.OrderMapper;
import com.appliance.recommend.mapper.OrderItemMapper;
import com.appliance.recommend.mapper.ProductMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private ProductMapper productMapper;

    private boolean isValidOrder(Order order) {
        Integer status = order.getStatus();
        return status != null && status >= 1 && status <= 3;
    }

    public Map<String, Object> getDashboardStats(Long merchantId) {
        Map<String, Object> stats = new HashMap<>();

        List<Order> allOrders;
        List<Product> allProducts;

        if (merchantId != null) {
            LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
            orderWrapper.eq(Order::getMerchantId, merchantId);
            allOrders = orderMapper.selectList(orderWrapper);

            LambdaQueryWrapper<Product> productWrapper = new LambdaQueryWrapper<>();
            productWrapper.eq(Product::getMerchantId, merchantId);
            allProducts = productMapper.selectList(productWrapper);
        } else {
            allOrders = orderMapper.selectList(null);
            allProducts = productMapper.selectList(null);
        }

        List<OrderItem> allOrderItems;
        if (merchantId != null && !allOrders.isEmpty()) {
            Set<Long> orderIds = allOrders.stream().map(Order::getId).collect(Collectors.toSet());
            LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
            itemWrapper.in(OrderItem::getOrderId, orderIds);
            allOrderItems = orderItemMapper.selectList(itemWrapper);
        } else {
            allOrderItems = orderItemMapper.selectList(null);
        }

        List<Order> validOrders = allOrders.stream()
                .filter(this::isValidOrder)
                .collect(Collectors.toList());

        long totalOrders = allOrders.size();
        long totalProducts = allProducts.size();
        BigDecimal totalRevenue = validOrders.stream()
                .map(Order::getPayAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        stats.put("totalOrders", totalOrders);
        stats.put("totalProducts", totalProducts);
        stats.put("totalRevenue", totalRevenue);
        stats.put("pendingOrders", allOrders.stream().filter(o -> o.getStatus() == 0).count());

        return stats;
    }

    public Map<String, Object> getQuarterlySales(int year, Long merchantId) {
        Map<String, Object> result = new HashMap<>();
        List<Order> orders;

        if (merchantId != null) {
            LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Order::getMerchantId, merchantId);
            orders = orderMapper.selectList(wrapper);
        } else {
            orders = orderMapper.selectList(null);
        }

        Map<Integer, List<Order>> ordersByQuarter = orders.stream()
                .filter(o -> o.getCreateTime() != null && o.getCreateTime().getYear() == year)
                .filter(this::isValidOrder)
                .collect(Collectors.groupingBy(o -> {
                    Month month = o.getCreateTime().getMonth();
                    if (month.getValue() <= 3) return 1;
                    else if (month.getValue() <= 6) return 2;
                    else if (month.getValue() <= 9) return 3;
                    else return 4;
                }));

        List<String> quarters = Arrays.asList("Q1", "Q2", "Q3", "Q4");
        List<BigDecimal> sales = new ArrayList<>();

        for (int q = 1; q <= 4; q++) {
            List<Order> quarterOrders = ordersByQuarter.getOrDefault(q, Collections.emptyList());
            BigDecimal quarterTotal = quarterOrders.stream()
                    .map(Order::getPayAmount)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            sales.add(quarterTotal);
        }

        result.put("quarters", quarters);
        result.put("sales", sales);
        return result;
    }

    public Map<String, Object> getSalesByBrand(Long merchantId) {
        Map<String, Object> result = new HashMap<>();
        List<Order> orders;
        List<Product> products;

        if (merchantId != null) {
            LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
            orderWrapper.eq(Order::getMerchantId, merchantId);
            orders = orderMapper.selectList(orderWrapper);

            LambdaQueryWrapper<Product> productWrapper = new LambdaQueryWrapper<>();
            productWrapper.eq(Product::getMerchantId, merchantId);
            products = productMapper.selectList(productWrapper);
        } else {
            orders = orderMapper.selectList(null);
            products = productMapper.selectList(null);
        }

        List<OrderItem> orderItems;
        if (merchantId != null && !orders.isEmpty()) {
            Set<Long> orderIds = orders.stream().map(Order::getId).collect(Collectors.toSet());
            LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
            itemWrapper.in(OrderItem::getOrderId, orderIds);
            orderItems = orderItemMapper.selectList(itemWrapper);
        } else {
            orderItems = orderItemMapper.selectList(null);
        }

        Set<Long> validOrderIds = orders.stream()
                .filter(this::isValidOrder)
                .map(Order::getId)
                .collect(Collectors.toSet());

        Map<Long, Product> productMap = products.stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        Map<String, BigDecimal> brandSales = new HashMap<>();

        for (OrderItem item : orderItems) {
            if (!validOrderIds.contains(item.getOrderId())) {
                continue;
            }
            Product product = productMap.get(item.getProductId());
            if (product != null && product.getBrand() != null) {
                String brand = product.getBrand();
                BigDecimal current = brandSales.getOrDefault(brand, BigDecimal.ZERO);
                brandSales.put(brand, current.add(item.getTotalPrice()));
            }
        }

        List<String> brands = new ArrayList<>(brandSales.keySet());
        List<BigDecimal> sales = brands.stream().map(brandSales::get).collect(Collectors.toList());

        result.put("brands", brands);
        result.put("sales", sales);
        return result;
    }

    public Map<String, Object> getSalesByCategory(Long merchantId) {
        Map<String, Object> result = new HashMap<>();
        List<Order> orders;
        List<Product> products;

        if (merchantId != null) {
            LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
            orderWrapper.eq(Order::getMerchantId, merchantId);
            orders = orderMapper.selectList(orderWrapper);

            LambdaQueryWrapper<Product> productWrapper = new LambdaQueryWrapper<>();
            productWrapper.eq(Product::getMerchantId, merchantId);
            products = productMapper.selectList(productWrapper);
        } else {
            orders = orderMapper.selectList(null);
            products = productMapper.selectList(null);
        }

        List<OrderItem> orderItems;
        if (merchantId != null && !orders.isEmpty()) {
            Set<Long> orderIds = orders.stream().map(Order::getId).collect(Collectors.toSet());
            LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
            itemWrapper.in(OrderItem::getOrderId, orderIds);
            orderItems = orderItemMapper.selectList(itemWrapper);
        } else {
            orderItems = orderItemMapper.selectList(null);
        }

        Set<Long> validOrderIds = orders.stream()
                .filter(this::isValidOrder)
                .map(Order::getId)
                .collect(Collectors.toSet());

        Map<Long, Product> productMap = products.stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        Map<Long, BigDecimal> categorySales = new HashMap<>();

        for (OrderItem item : orderItems) {
            if (!validOrderIds.contains(item.getOrderId())) {
                continue;
            }
            Product product = productMap.get(item.getProductId());
            if (product != null && product.getCategoryId() != null) {
                Long categoryId = product.getCategoryId();
                BigDecimal current = categorySales.getOrDefault(categoryId, BigDecimal.ZERO);
                categorySales.put(categoryId, current.add(item.getTotalPrice()));
            }
        }

        List<Long> categoryIds = new ArrayList<>(categorySales.keySet());
        List<BigDecimal> sales = categoryIds.stream().map(categorySales::get).collect(Collectors.toList());

        result.put("categoryIds", categoryIds);
        result.put("sales", sales);
        return result;
    }
}
