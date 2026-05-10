package com.appliance.recommend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.appliance.recommend.entity.Logistics;
import com.appliance.recommend.mapper.LogisticsMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class LogisticsService extends ServiceImpl<LogisticsMapper, Logistics> {

    public Logistics getLogisticsByOrderId(Long orderId) {
        Logistics logistics = getOne(new LambdaQueryWrapper<Logistics>()
                .eq(Logistics::getOrderId, orderId)
                .last("LIMIT 1"));
        
        if (logistics == null) {
            logistics = createMockLogistics(orderId);
        }
        
        return logistics;
    }

    @Transactional
    private Logistics createMockLogistics(Long orderId) {
        Logistics logistics = new Logistics();
        logistics.setOrderId(orderId);
        logistics.setTrackingNumber("SF" + System.currentTimeMillis());
        logistics.setCompany("顺丰速运");
        logistics.setStatus(2);
        logistics.setCurrentLocation("北京市朝阳区");
        
        String detail = "[" +
            "{\"time\":\"" + LocalDateTime.now().minusDays(3).toString() + "\",\"content\":\"商家已发货，等待快递员揽收\"}," +
            "{\"time\":\"" + LocalDateTime.now().minusDays(2).toString() + "\",\"content\":\"快递员已揽收，正在运输中\"}," +
            "{\"time\":\"" + LocalDateTime.now().minusDays(1).toString() + "\",\"content\":\"包裹已到达【北京转运中心】\"}," +
            "{\"time\":\"" + LocalDateTime.now().toString() + "\",\"content\":\"包裹正在派送中，预计今天送达\"}" +
            "]";
        logistics.setDetail(detail);
        
        save(logistics);
        return logistics;
    }

    public Logistics createLogistics(Logistics logistics) {
        save(logistics);
        return logistics;
    }

    public boolean updateLogistics(Logistics logistics) {
        return updateById(logistics);
    }
}
