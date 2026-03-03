package com.example.demo.DTO;

import lombok.Data;

@Data
public class SecuritySettingsDTO {

    /**
     * 是否开启邮箱验证
     * **/
    private Boolean emailVerification = false;

    /**
     * 登录提醒开关
     * **/
    private Boolean loginAlert = true;

    /**
     * 登录失败锁定开关
     * **/
    private Boolean loginLockEnabled = true;


    /**
     * 登录失败锁定阈值
     * **/
    private Integer loginFailureThreshold = 5;


    /**
     * 登录失败锁定时间（单位：分钟）
     * **/
    private Integer lockDuration = 10;


}
