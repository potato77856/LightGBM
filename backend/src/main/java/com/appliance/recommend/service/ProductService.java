package com.appliance.recommend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.appliance.recommend.entity.Product;
import com.appliance.recommend.mapper.ProductMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService extends ServiceImpl<ProductMapper, Product> {

    public List<Product> getAllProducts() {
        return list(new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, 1)
                .orderByDesc(Product::getSales));
    }

    public List<Product> getProductsByMerchantId(Long merchantId) {
        return list(new LambdaQueryWrapper<Product>()
                .eq(Product::getMerchantId, merchantId)
                .orderByDesc(Product::getCreateTime));
    }

    public Product getProductById(Long id) {
        return getById(id);
    }

    public List<Product> getHotProducts(int limit) {
        return list(new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, 1)
                .orderByDesc(Product::getSales)
                .last("LIMIT " + limit));
    }

    public boolean decreaseStock(Long productId, int quantity) {
        Product product = getById(productId);
        if (product == null || product.getStock() < quantity) {
            return false;
        }
        product.setStock(product.getStock() - quantity);
        product.setSales(product.getSales() + quantity);
        return updateById(product);
    }

    @Transactional
    public boolean batchUpdateStatus(List<Long> ids, Integer status) {
        return update().in("id", ids).set("status", status).update();
    }

    @Transactional
    public boolean batchUpdateStock(List<Long> ids, Integer stock) {
        return update().in("id", ids).set("stock", stock).update();
    }

    public boolean addProduct(Product product) {
        if (product.getPrice() != null) {
            BigDecimal price = product.getPrice();
            if (price.compareTo(new BigDecimal("2000")) <= 0) {
                product.setPriceRange(1);
            } else if (price.compareTo(new BigDecimal("5000")) <= 0) {
                product.setPriceRange(2);
            } else {
                product.setPriceRange(3);
            }
        }
        if (product.getSales() == null) {
            product.setSales(0);
        }
        if (product.getStatus() == null) {
            product.setStatus(1);
        }
        return save(product);
    }

    public boolean updateProduct(Product product) {
        return updateById(product);
    }
}
