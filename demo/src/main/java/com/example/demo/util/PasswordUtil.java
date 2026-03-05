package com.example.demo.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 密码工具类
 */
@Component
public class PasswordUtil {

    private final BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();

    /**
     * 验证密码是否匹配
     *
     * @param inputPassword 用户输入的明文密码
     * @param storedPassword 数据库中存储的密码（可能是明文或BCrypt格式）
     * @return 是否匹配
     */
    public boolean validatePassword(String inputPassword, String storedPassword) {
        if (inputPassword == null || storedPassword == null) {
            return false;
        }

        // 检查存储的密码是否已经是BCrypt格式（以$2a$、$2b$或$2y$开头）
        if (isBcryptFormat(storedPassword)) {
            // 如果是BCrypt格式，使用BCrypt验证
            return bCryptPasswordEncoder.matches(inputPassword, storedPassword);
        } else {
            // 如果不是BCrypt格式，可能是明文，直接比较
            return inputPassword.equals(storedPassword);
        }
    }

    /**
     * 加密密码
     *
     * @param rawPassword 明文密码
     * @return 加密后的密码
     */
    public String encodePassword(String rawPassword) {
        return bCryptPasswordEncoder.encode(rawPassword);
    }

    /**
     * 检查密码是否为BCrypt格式
     *
     * @param password 待检查的密码
     * @return 是否为BCrypt格式
     */
    public boolean isBcryptFormat(String password) {
        return password != null &&
                (password.startsWith("$2a$") ||
                        password.startsWith("$2b$") ||
                        password.startsWith("$2y$"));
    }

    /**
     * 检查密码是否需要重新加密
     *
     * @param password 待检查的密码
     * @return 是否需要重新加密
     */
    public boolean isRehashNeeded(String password) {
        return !isBcryptFormat(password);
    }
}