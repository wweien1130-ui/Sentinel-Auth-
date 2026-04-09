package com.example.demo.Service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.Entity.SalaryTemplate;
import com.example.demo.Mapper.SalaryTemplateMapper;
import com.example.demo.Service.ISalaryTemplateService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 工资模板服务实现
 * </p>
 *
 * @author author
 * @since 2026-04-05
 */
@Service
public class SalaryTemplateServiceImpl extends ServiceImpl<SalaryTemplateMapper, SalaryTemplate> implements ISalaryTemplateService {

    @Override
    public SalaryTemplate getTemplateByPositionLevel(Long orgId, String positionLevel) {
        return getOne(new LambdaQueryWrapper<SalaryTemplate>()
                .eq(SalaryTemplate::getOrgId, orgId)
                .eq(SalaryTemplate::getPositionLevel, positionLevel)
                .eq(SalaryTemplate::getIsActive, 1)
                .last("LIMIT 1"));
    }

    @Override
    public SalaryTemplate saveOrUpdateTemplate(SalaryTemplate salaryTemplate) {
        if (salaryTemplate.getTemplateId() == null) {
            salaryTemplate.setCreatedAt(LocalDateTime.now());
        }
        salaryTemplate.setUpdatedAt(LocalDateTime.now());

        saveOrUpdate(salaryTemplate);
        return salaryTemplate;
    }

    @Override
    public List<SalaryTemplate> getTemplatesByOrgId(Long orgId) {
        return list(new LambdaQueryWrapper<SalaryTemplate>()
                .eq(SalaryTemplate::getOrgId, orgId)
                .orderByDesc(SalaryTemplate::getCreatedAt));
    }

    @Override
    public boolean activateTemplate(Long templateId) {
        // 先将所有模板设置为非激活状态
        SalaryTemplate template = getById(templateId);
        if (template == null) {
            return false;
        }

        // 批量更新该组织的所有模板为非激活
        List<SalaryTemplate> templates = list(new LambdaQueryWrapper<SalaryTemplate>()
                .eq(SalaryTemplate::getOrgId, template.getOrgId())
                .eq(SalaryTemplate::getPositionLevel, template.getPositionLevel()));
        for (SalaryTemplate t : templates) {
            t.setIsActive(0);
            t.setUpdatedAt(LocalDateTime.now());
            updateById(t);
        }

        // 将当前模板设置为激活状态
        template.setIsActive(1);
        template.setUpdatedAt(LocalDateTime.now());
        return updateById(template);
    }

    @Override
    public boolean deleteTemplate(Long templateId) {
        return removeById(templateId);
    }

}