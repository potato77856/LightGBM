package com.appliance.recommend.controller;

import com.appliance.recommend.common.Result;
import com.appliance.recommend.entity.Merchant;
import com.appliance.recommend.service.MerchantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/merchants")
public class MerchantController {

    @Autowired
    private MerchantService merchantService;

    @GetMapping("/{id}")
    public Result<Merchant> getMerchantById(@PathVariable Long id) {
        Merchant merchant = merchantService.getMerchantById(id);
        if (merchant == null) {
            return Result.error("商家不存在");
        }
        return Result.success(merchant);
    }

    @GetMapping("/nearby")
    public Result<List<Merchant>> getNearbyMerchants(
            @RequestParam BigDecimal lat,
            @RequestParam BigDecimal lng,
            @RequestParam(defaultValue = "10") int limit) {
        return Result.success(merchantService.getNearbyMerchants(lat, lng, limit));
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");
        
        Merchant merchant = merchantService.getMerchantByUsername(username);
        if (merchant == null) {
            return Result.error("商家不存在");
        }
        
        if (!merchant.getPassword().equals(password)) {
            return Result.error("密码错误");
        }
        
        if (merchant.getStatus() != 1) {
            return Result.error("账号已被禁用");
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("merchant", merchant);
        data.put("token", "merchant_token_" + merchant.getId());
        data.put("role", "merchant");
        
        return Result.success(data);
    }

    @PostMapping("/register")
    public Result<Map<String, Object>> register(@RequestBody Map<String, String> registerRequest) {
        String username = registerRequest.get("username");
        String password = registerRequest.get("password");
        String name = registerRequest.get("name");
        String phone = registerRequest.get("phone");
        
        if (username == null || username.trim().isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (password == null || password.trim().isEmpty()) {
            return Result.error("密码不能为空");
        }
        
        Merchant existingMerchant = merchantService.getMerchantByUsername(username);
        if (existingMerchant != null) {
            return Result.error("用户名已存在");
        }
        
        Merchant merchant = new Merchant();
        merchant.setUsername(username);
        merchant.setPassword(password);
        merchant.setName(name != null ? name : username);
        merchant.setPhone(phone);
        merchant.setStatus(1);
        merchant.setCreateTime(LocalDateTime.now());
        merchant.setUpdateTime(LocalDateTime.now());
        
        merchantService.save(merchant);
        
        Map<String, Object> data = new HashMap<>();
        data.put("merchant", merchant);
        data.put("token", "merchant_token_" + merchant.getId());
        data.put("role", "merchant");
        
        return Result.success(data);
    }
}
