package com.example.demo.VO;

import lombok.Data;

import java.time.LocalDateTime;
@Data
public class LoginDeviceVO {

    /**
     * 登录设备ID
     * **/

    private String deviceId;

    /**
     * 设备名称
     */
    private String deviceName;

    /**
     * 浏览器信息
     */
    private String browser;

    /**
     * 操作系统
     */
    private String os;

    /**
     * IP地址
     */
    private String ipAddress;

    /**
     * 地理位置
     */
    private String location;

    /**
     * 登录时间
     */
    private LocalDateTime loginTime;

    /**
     * 最后活跃时间
     */
    private LocalDateTime lastActiveTime;

    /**
     * 设备状态（在线/离线）
     */
    private String status;

    /**
     * 登录令牌（用于强制下线）
     */
    private String token;

}
