package com.appliance.recommend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.appliance.recommend.entity.Merchant;
import com.appliance.recommend.mapper.MerchantMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MerchantService extends ServiceImpl<MerchantMapper, Merchant> {

    public Merchant getMerchantById(Long id) {
        return getById(id);
    }

    public Merchant getMerchantByUsername(String username) {
        return getOne(new LambdaQueryWrapper<Merchant>()
                .eq(Merchant::getUsername, username));
    }

    public List<Merchant> getNearbyMerchants(BigDecimal userLat, BigDecimal userLng, int limit) {
        List<Merchant> allMerchants = list(new LambdaQueryWrapper<Merchant>()
                .eq(Merchant::getStatus, 1));

        return allMerchants.stream()
                .filter(m -> m.getLatitude() != null && m.getLongitude() != null)
                .sorted(Comparator.comparingDouble(m -> calculateDistance(
                        userLat.doubleValue(), userLng.doubleValue(),
                        m.getLatitude().doubleValue(), m.getLongitude().doubleValue())))
                .limit(limit)
                .collect(Collectors.toList());
    }

    private double calculateDistance(double lat1, double lng1, double lat2, double lng2) {
        final int R = 6371;
        double latDistance = Math.toRadians(lat2 - lat1);
        double lngDistance = Math.toRadians(lng2 - lng1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lngDistance / 2) * Math.sin(lngDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}
