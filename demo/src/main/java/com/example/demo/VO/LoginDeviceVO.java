package com.example.demo.VO;

import com.baomidou.mybatisplus.annotation.TableField;
import com.example.demo.entity.SecurityLog;
import lombok.Data;

import java.time.LocalDateTime;
@Data
public class LoginDeviceVO {

    /**
     * 登录设备ID
     * **/

    @TableField("adminId")
    private Long deviceId;

    /**
     * 设备名称
     */
    @TableField("deviceInfo")
    private String device;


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
//    private LocalDateTime lastActiveTime;

    /**
     * 设备状态（在线/离线）
     */
    @TableField("result")
    private String status;

    /**
     * 登录令牌（用于强制下线）
     */
    @TableField(exist = false)
    private String token;

    /**
     * 用户名
     */
    @TableField(exist = false)
    private String username;


    /**
     * token得要去sa-token里面通过getToken()方法获取
     *
     * **/
    public static LoginDeviceVO fromEntity(SecurityLog securityLog, String username){
        LoginDeviceVO lVO = new LoginDeviceVO();
        lVO.setDeviceId(securityLog.getId());
        lVO.setDevice(securityLog.getDeviceInfo());
        lVO.setIpAddress(securityLog.getIpAddress());
        lVO.setLocation(securityLog.getLocation());
        lVO.setLoginTime(securityLog.getActionTime());
        lVO.setStatus(securityLog.getResult());
        lVO.setToken(securityLog.getToken()); // 设置token用于强制下线
        lVO.setUsername(username); // 设置用户名
        return lVO;

    }

}