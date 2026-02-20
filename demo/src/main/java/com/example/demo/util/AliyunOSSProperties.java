package com.example.demo.util;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


    @Component
    @ConfigurationProperties(prefix = "aliyun.oss")
    @Data
    public class AliyunOSSProperties {
        private String endpoint;
        private String bucketName;
        private String region;
    }


