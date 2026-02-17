package com.example.demo.config;

import cn.dev33.satoken.dao.SaTokenDao;
import cn.dev33.satoken.dao.SaTokenDaoRedis;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;

@Configuration
public class SaTokenRedisConfig {

    @Bean
    public SaTokenDao saTokenDao(RedisConnectionFactory redisConnectionFactory) {
        SaTokenDaoRedis saTokenDaoRedis = new SaTokenDaoRedis();
        saTokenDaoRedis.init(redisConnectionFactory);
        return saTokenDaoRedis;
    }
}