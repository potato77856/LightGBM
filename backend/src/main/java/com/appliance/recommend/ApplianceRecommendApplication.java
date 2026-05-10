package com.appliance.recommend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.appliance.recommend.mapper")
public class ApplianceRecommendApplication {
    public static void main(String[] args) {
        SpringApplication.run(ApplianceRecommendApplication.class, args);
    }
}
