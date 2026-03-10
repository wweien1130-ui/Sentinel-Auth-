package com.example.demo.Entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 安全日志实体类
 */
@Data
@TableName("security_log")
public class SecurityLog {

    @Schema(description = "安全日志ID", example = "1001")
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 管理员ID
     */
    @Schema(description = "管理员ID", example = "1001")
    @TableField("admin_id")
    private Long adminId;

    /**
     * 操作类型（登录、修改密码、安全设置等）
     */
    @Schema(description = "操作类型", example = "LOGIN")
    @TableField("action_type")
    private String actionType;

    /**
     * 操作描述
     */
    @Schema(description = "操作描述", example = "用户登录系统")
    @TableField("action_desc")
    private String actionDesc;

    /**
     * IP地址
     */
    @Schema(description = "IP地址", example = "192.168.1.1")
    @TableField("ip_address")
    private String ipAddress;

    /**
     * 设备信息
     */
    @Schema(description = "设备信息", example = "Windows Chrome")
    @TableField("device_info")
    private String deviceInfo;



    /**
     * 操作时间
     */
    @Schema(description = "操作时间", example = "2024-01-15T10:30:00")
    @TableField("action_time")
    private LocalDateTime actionTime;

    /**
     * 操作结果（成功/失败）
     */
    @Schema(description = "操作结果", example = "成功")
    @TableField("result")
    private String result;

    /**
     * 失败原因
     */
    @Schema(description = "失败原因", example = "密码错误")
    @TableField("failure_reason")
    private String failureReason;

    /**
     * Token值
     */
    @Schema(description = "Token值", example = "a1b2c3d4-e5f6-g7h8-i9j0-k1l2m3n4o5p6")
    @TableField("token")
    private String token;


//    @TableField("operator")
//    private String operator;


}