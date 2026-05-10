package com.appliance.recommend.controller;

import com.appliance.recommend.common.Result;
import com.appliance.recommend.entity.Favorite;
import com.appliance.recommend.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @GetMapping("/user/{userId}")
    public Result<List<Favorite>> getFavoritesByUserId(@PathVariable Long userId) {
        return Result.success(favoriteService.getFavoritesByUserId(userId));
    }

    @GetMapping("/check")
    public Result<Boolean> isFavorite(@RequestParam Long userId, @RequestParam Long productId) {
        return Result.success(favoriteService.isFavorite(userId, productId));
    }

    @PostMapping
    public Result<Favorite> addFavorite(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        Long productId = Long.valueOf(params.get("productId").toString());
        return Result.success(favoriteService.addFavorite(userId, productId));
    }

    @DeleteMapping
    public Result<Boolean> removeFavorite(@RequestParam Long userId, @RequestParam Long productId) {
        return Result.success(favoriteService.removeFavorite(userId, productId));
    }
}
