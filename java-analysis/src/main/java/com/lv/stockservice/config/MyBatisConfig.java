package com.lv.stockservice.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan("com.lv.stockservice.mapper")
public class MyBatisConfig {
}
