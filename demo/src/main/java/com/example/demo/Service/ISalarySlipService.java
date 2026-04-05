package com.example.demo.Service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.Entity.SalarySlip;

import java.time.LocalDate;
import java.util.List;

/**
 * <p>
 * 工资条服务接口
 * </p>
 *
 * @author author
 * @since 2026-04-05
 */
public interface ISalarySlipService extends IService<SalarySlip> {

    /**
     * 生成工资条
     * @param userId 用户ID
     * @param salaryMonth 工资月份
     * @return 生成的工资条
     */
    SalarySlip generateSalarySlip(Long userId, LocalDate salaryMonth);

    /**
     * 获取用户的工资条列表
     * @param userId 用户ID
     * @param startMonth 开始月份
     * @param endMonth 结束月份
     * @return 工资条列表
     */
    List<SalarySlip> getUserSalarySlips(Long userId, LocalDate startMonth, LocalDate endMonth);

    /**
     * 获取用户指定月份的工资条
     * @param userId 用户ID
     * @param salaryMonth 工资月份
     * @return 工资条
     */
    SalarySlip getSalarySlipByMonth(Long userId, LocalDate salaryMonth);

    /**
     * 批量发放工资
     * @param orgId 组织ID
     * @param salaryMonth 工资月份
     * @return 发放结果
     */
    boolean batchPaySalary(Long orgId, LocalDate salaryMonth);

}
