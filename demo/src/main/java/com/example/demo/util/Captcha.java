package com.example.demo.util;

import lombok.Data;

@Data
public class Captcha {
    /**
     * 验证码id
     * **/
        private String captureId;
    /**
     * 验证码图片
     * **/
        private String captureImage;
}
