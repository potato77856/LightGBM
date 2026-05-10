package com.appliance.recommend.controller;

import com.appliance.recommend.common.Result;
import com.appliance.recommend.entity.Product;
import com.appliance.recommend.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping
    public Result<List<Product>> getAllProducts() {
        return Result.success(productService.getAllProducts());
    }

    @GetMapping("/merchant/{merchantId}")
    public Result<List<Product>> getProductsByMerchantId(@PathVariable Long merchantId) {
        return Result.success(productService.getProductsByMerchantId(merchantId));
    }

    @GetMapping("/all")
    public Result<List<Product>> getAllProductsForMerchant() {
        return Result.success(productService.list());
    }

    @GetMapping("/{id}")
    public Result<Product> getProductById(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        if (product == null) {
            return Result.error("商品不存在");
        }
        return Result.success(product);
    }

    @GetMapping("/hot")
    public Result<List<Product>> getHotProducts(@RequestParam(defaultValue = "10") int limit) {
        return Result.success(productService.getHotProducts(limit));
    }

    @PostMapping
    public Result<Boolean> addProduct(@RequestBody Product product) {
        return Result.success(productService.addProduct(product));
    }

    @PutMapping("/{id}")
    public Result<Boolean> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        product.setId(id);
        return Result.success(productService.updateProduct(product));
    }

    @PutMapping("/{id}/status")
    public Result<Boolean> updateProductStatus(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Product product = productService.getById(id);
        if (product == null) {
            return Result.error("商品不存在");
        }
        Integer status = Integer.valueOf(params.get("status").toString());
        product.setStatus(status);
        return Result.success(productService.updateById(product));
    }

    @PutMapping("/{id}/stock")
    public Result<Boolean> updateProductStock(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Product product = productService.getById(id);
        if (product == null) {
            return Result.error("商品不存在");
        }
        Integer stock = Integer.valueOf(params.get("stock").toString());
        product.setStock(stock);
        return Result.success(productService.updateById(product));
    }

    @PutMapping("/{id}/price")
    public Result<Boolean> updateProductPrice(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Product product = productService.getById(id);
        if (product == null) {
            return Result.error("商品不存在");
        }
        BigDecimal price = new BigDecimal(params.get("price").toString());
        product.setPrice(price);
        return Result.success(productService.updateById(product));
    }

    @PostMapping("/batch/status")
    public Result<Boolean> batchUpdateStatus(@RequestBody Map<String, Object> params) {
        @SuppressWarnings("unchecked")
        List<Long> ids = (List<Long>) params.get("ids");
        Integer status = Integer.valueOf(params.get("status").toString());
        return Result.success(productService.batchUpdateStatus(ids, status));
    }

    @PostMapping("/batch/stock")
    public Result<Boolean> batchUpdateStock(@RequestBody Map<String, Object> params) {
        @SuppressWarnings("unchecked")
        List<Long> ids = (List<Long>) params.get("ids");
        Integer stock = Integer.valueOf(params.get("stock").toString());
        return Result.success(productService.batchUpdateStock(ids, stock));
    }
}
