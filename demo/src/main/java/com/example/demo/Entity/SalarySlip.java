package com.example.demo.Entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.time.LocalDate;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 工资条表
 * </p>
 *
 * @author author
 * @since 2026-04-05
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("salary_slip")
public class SalarySlip implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 工资条ID
     */
    @TableId(value = "slip_id", type = IdType.AUTO)
    private Long slipId;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 工资月份
     */
    @TableField("salary_month")
    private LocalDate salaryMonth;

    /**
     * 基本工资
     */
    @TableField("base_salary")
    private BigDecimal baseSalary;

    /**
     * 奖金
     */
    @TableField("bonus")
    private BigDecimal bonus;

    /**
     * 津贴
     */
    @TableField("allowance")
    private BigDecimal allowance;

    /**
     * 扣除
     */
    @TableField("deduction")
    private BigDecimal deduction;

    /**
     * 实发工资
     */
    @TableField("total")
    private BigDecimal total;

    /**
     * 状态：未发放/已发放
     */
    @TableField("status")
    private String status;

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
