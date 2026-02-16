package com.example.demo.config;

import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.google.code.kaptcha.util.Config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Properties;

@Configuration
public class KaptchaConfig {
    @Bean
    public DefaultKaptcha producer() {
        Properties properties = new Properties();
        // 验证码基本配置
        properties.put("kaptcha.border", "no");
        properties.put("kaptcha.textproducer.font.color", "black");
        properties.put("kaptcha.textproducer.char.space", "5");
        properties.put("kaptcha.image.height", "40");
        properties.put("kaptcha.image.width", "120");
        properties.put("kaptcha.textproducer.font.size", "30");

        // 增强安全性配置
        properties.put("kaptcha.textproducer.char.length", "4"); // 验证码长度
        properties.put("kaptcha.textproducer.char.string", "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ"); // 验证码字符集
        properties.put("kaptcha.noise.impl", "com.google.code.kaptcha.impl.NoNoise"); // 更简单的噪点实现
        properties.put("kaptcha.noise.color", "black"); // 噪点颜色
        properties.put("kaptcha.background.clear.from", "white"); // 背景颜色开始
        properties.put("kaptcha.background.clear.to", "white"); // 背景颜色结束
        properties.put("kaptcha.textproducer.font.names", "Arial,Courier"); // 字体

        Config config = new Config(properties);
        DefaultKaptcha defaultKaptcha = new DefaultKaptcha();
        defaultKaptcha.setConfig(config);
        return defaultKaptcha;
    }
}