package com.example.demo.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class CaptchCache {

    @Autowired
    private StringRedisTemplate redisTemplate;

    //验证码过期时间（秒）
    private static final long CAPTCHA_EXPIRE_SECONDS = 180;

    //存储验证码
    public void storeCaptcha(String captchaId, String captcha) {
        // 使用Redis存储验证码，设置过期时间为180秒
        redisTemplate.opsForValue().set(getRedisKey(captchaId), captcha, CAPTCHA_EXPIRE_SECONDS, TimeUnit.SECONDS);
    }

    //删除验证码
    public void removeCaptcha(String captchaId) {
        redisTemplate.delete(getRedisKey(captchaId));
    }

    //验证验证码
    public boolean validateCaptcha(String captchaId, String captcha) {
        String storedCaptcha = getCaptcha(captchaId);
        if (storedCaptcha == null) {
            return false; // 验证码不存在或已过期
        }

        // 验证验证码（忽略大小写）
        boolean isValid = storedCaptcha.equalsIgnoreCase(captcha);

        // 验证完成后删除验证码（一次性使用）
        if (isValid) {
            removeCaptcha(captchaId);
        }

        return isValid;
    }

    // 获取验证码
    public String getCaptcha(String captchaId) {
        return redisTemplate.opsForValue().get(getRedisKey(captchaId));
    }

    // 构建Redis键名
    private String getRedisKey(String captchaId) {
        return "captcha:" + captchaId;
    }
}