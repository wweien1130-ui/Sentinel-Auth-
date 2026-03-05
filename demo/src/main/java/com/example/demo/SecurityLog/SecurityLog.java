package com.example.demo.SecurityLog;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 安全日志表
 * </p>
 *
 * @author author
 * @since 2026-03-05
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("security_log")
public class SecurityLog implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 安全日志ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 管理员ID
     */
    private Long adminId;

    /**
     * 操作类型（LOGIN、CHANGE_PASSWORD、SECURITY_SETTINGS等）
     */
    private String actionType;

    /**
     * 操作描述
     */
    private String actionDesc;

    /**
     * IP地址
     */
    private String ipAddress;

    /**
     * 设备信息
     */
    private String deviceInfo;

    /**
     * 地理位置
     */
    private String location;

    /**
     * 操作时间
     */
    private LocalDateTime actionTime;

    /**
     * 操作结果（SUCCESS/FAILED）
     */
    private String result;

    /**
     * 失败原因
     */
    private String failureReason;


}
