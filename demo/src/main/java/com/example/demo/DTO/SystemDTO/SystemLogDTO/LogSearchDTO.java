package com.example.demo.DTO.SystemDTO.SystemLogDTO;


import com.baomidou.mybatisplus.annotation.TableField;
import com.example.demo.Entity.SystemLogs;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.time.LocalDateTime;

@Data
public class LogSearchDTO {

    /**
     * 操作时间
     */
    private LocalDateTime actionTime;

    @TableField(exist = false)
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    /**
     * 结束时间
     */
    @TableField(exist = false)
    private LocalDateTime endTime;


    /**
     * 操作类型（LOGIN/CHANGE_PASSWORD/SECURITY_SETTINGS等）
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
     * 操作结果（SUCCESS/FAILED）
     */
    private String result;

    /**
     * 失败原因
     */
    private String failureReason;

    /**
     * 操作人
     */
//    private String operator;


    public static LogSearchDTO fromEnetity(SystemLogs entity) {
        LogSearchDTO dto = new LogSearchDTO();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

}