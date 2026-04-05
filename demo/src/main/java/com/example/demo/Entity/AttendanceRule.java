package com.example.demo.Entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.time.LocalTime;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 考勤规则表
 * </p>
 *
 * @author author
 * @since 2026-04-05
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("attendance_rule")
public class AttendanceRule implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 规则ID
     */
    @TableId(value = "rule_id", type = IdType.AUTO)
    private Long ruleId;

    /**
     * 组织ID
     */
    @TableField("org_id")
    private Long orgId;

    /**
     * 上班时间
     */
    @TableField("work_start_time")
    private LocalTime workStartTime;

    /**
     * 下班时间
     */
    @TableField("work_end_time")
    private LocalTime workEndTime;

    /**
     * 迟到容忍分钟
     */
    @TableField("late_tolerance")
    private Integer lateTolerance;

    /**
     * 早退容忍分钟
     */
    @TableField("early_leave_tolerance")
    private Integer earlyLeaveTolerance;

    /**
     * 加班开始时间
     */
    @TableField("overtime_start_time")
    private LocalTime overtimeStartTime;

    /**
     * 是否启用：1-启用，0-禁用
     */
    @TableField("is_active")
    private Integer isActive;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField("updated_at")
    private LocalDateTime updatedAt;

}
