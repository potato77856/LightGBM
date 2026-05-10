package com.appliance.recommend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.appliance.recommend.entity.Cart;
import com.appliance.recommend.entity.Product;
import com.appliance.recommend.mapper.CartMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CartService extends ServiceImpl<CartMapper, Cart> {

    @Autowired
    private ProductService productService;

    public List<Cart> getCartByUserId(Long userId) {
        return list(new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId)
                .orderByDesc(Cart::getCreateTime));
    }

    public Cart addToCart(Long userId, Long productId, Integer quantity) {
        Product product = productService.getProductById(productId);
        if (product == null) {
            return null;
        }

        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId)
                .eq(Cart::getProductId, productId);
        Cart existingCart = getOne(wrapper);
        
        int totalQuantity = quantity;
        if (existingCart != null) {
            totalQuantity = existingCart.getQuantity() + quantity;
        }

        if (product.getStock() < totalQuantity) {
            return null;
        }
        
        if (existingCart != null) {
            existingCart.setQuantity(totalQuantity);
            updateById(existingCart);
            return existingCart;
        } else {
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setProductId(productId);
            cart.setQuantity(quantity);
            save(cart);
            return cart;
        }
    }

    public boolean updateQuantity(Long cartId, Integer quantity) {
        Cart cart = getById(cartId);
        if (cart == null) {
            return false;
        }

        Product product = productService.getProductById(cart.getProductId());
        if (product == null || product.getStock() < quantity) {
            return false;
        }

        cart.setQuantity(quantity);
        return updateById(cart);
    }

    public boolean removeFromCart(Long cartId) {
        return removeById(cartId);
    }

    public boolean clearCart(Long userId) {
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId);
        return remove(wrapper);
    }
}
