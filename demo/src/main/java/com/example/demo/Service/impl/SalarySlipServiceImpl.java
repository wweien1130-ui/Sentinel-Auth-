package com.example.demo.Service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.Entity.SalarySlip;
import com.example.demo.Entity.SalaryTemplate;
import com.example.demo.Mapper.SalarySlipMapper;
import com.example.demo.Service.ISalarySlipService;
import com.example.demo.Service.ISalaryTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * <p>
 * 工资条服务实现
 * </p>
 *
 * @author author
 * @since 2026-04-05
 */
@Service
public class SalarySlipServiceImpl extends ServiceImpl<SalarySlipMapper, SalarySlip> implements ISalarySlipService {

    @Autowired
    private ISalaryTemplateService salaryTemplateService;

    @Override
    public SalarySlip generateSalarySlip(Long userId, LocalDate salaryMonth) {
        // 检查是否已存在该月工资条
        SalarySlip existingSlip = getOne(new LambdaQueryWrapper<SalarySlip>()
                .eq(SalarySlip::getUserId, userId)
                .eq(SalarySlip::getSalaryMonth, salaryMonth)
                .last("LIMIT 1"));

        if (existingSlip != null) {
            return existingSlip;
        }

        // 获取工资模板（这里简化处理，实际应该根据用户职位获取）
        SalaryTemplate template = salaryTemplateService.getTemplateByPositionLevel(1L, "普通员工");
        if (template == null) {
            // 使用默认模板
            template = new SalaryTemplate();
            template.setBaseSalary(new BigDecimal(5000));
            template.setAllowance(new BigDecimal(1000));
        }

        // 生成工资条
        SalarySlip slip = new SalarySlip();
        slip.setUserId(userId);
        slip.setSalaryMonth(salaryMonth);
        slip.setBaseSalary(template.getBaseSalary());
        slip.setAllowance(template.getAllowance());
        slip.setBonus(new BigDecimal(0));
        slip.setDeduction(new BigDecimal(0));
        slip.setTotal(template.getBaseSalary().add(template.getAllowance()));
        slip.setStatus("未发放");

        save(slip);
        return slip;
    }

    @Override
    public List<SalarySlip> getUserSalarySlips(Long userId, LocalDate startMonth, LocalDate endMonth) {
        return list(new LambdaQueryWrapper<SalarySlip>()
                .eq(SalarySlip::getUserId, userId)
                .between(SalarySlip::getSalaryMonth, startMonth, endMonth)
                .orderByDesc(SalarySlip::getSalaryMonth));
    }

    @Override
    public SalarySlip getSalarySlipByMonth(Long userId, LocalDate salaryMonth) {
        return getOne(new LambdaQueryWrapper<SalarySlip>()
                .eq(SalarySlip::getUserId, userId)
                .eq(SalarySlip::getSalaryMonth, salaryMonth)
                .last("LIMIT 1"));
    }

    @Override
    public boolean batchPaySalary(Long orgId, LocalDate salaryMonth) {
        // 这里简化处理，实际应该根据组织ID获取所有员工并发放工资
        List<SalarySlip> slips = list(new LambdaQueryWrapper<SalarySlip>()
                .eq(SalarySlip::getStatus, "未发放")
                .eq(SalarySlip::getSalaryMonth, salaryMonth));

        for (SalarySlip slip : slips) {
            slip.setStatus("已发放");
            updateById(slip);
        }

        return true;
    }

}
