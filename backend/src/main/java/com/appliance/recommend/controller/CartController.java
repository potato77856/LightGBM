package com.appliance.recommend.controller;

import com.appliance.recommend.common.Result;
import com.appliance.recommend.entity.Cart;
import com.appliance.recommend.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @GetMapping("/user/{userId}")
    public Result<List<Cart>> getCartByUserId(@PathVariable Long userId) {
        return Result.success(cartService.getCartByUserId(userId));
    }

    @PostMapping("/add")
    public Result<Cart> addToCart(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        Long productId = Long.valueOf(params.get("productId").toString());
        Integer quantity = Integer.valueOf(params.get("quantity").toString());
        Cart cart = cartService.addToCart(userId, productId, quantity);
        if (cart == null) {
            return Result.error("库存不足，无法添加到购物车");
        }
        return Result.success(cart);
    }

    @PutMapping("/update")
    public Result<Boolean> updateQuantity(@RequestBody Map<String, Object> params) {
        Long cartId = Long.valueOf(params.get("cartId").toString());
        Integer quantity = Integer.valueOf(params.get("quantity").toString());
        boolean success = cartService.updateQuantity(cartId, quantity);
        if (!success) {
            return Result.error("库存不足，无法修改数量");
        }
        return Result.success(true);
    }

    @DeleteMapping("/remove/{cartId}")
    public Result<Boolean> removeFromCart(@PathVariable Long cartId) {
        return Result.success(cartService.removeFromCart(cartId));
    }

    @DeleteMapping("/clear/{userId}")
    public Result<Boolean> clearCart(@PathVariable Long userId) {
        return Result.success(cartService.clearCart(userId));
    }
}
