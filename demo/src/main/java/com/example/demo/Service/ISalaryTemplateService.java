package com.example.demo.Service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.Entity.SalaryTemplate;

import java.util.List;

/**
 * <p>
 * 工资模板服务接口
 * </p>
 *
 * @author author
 * @since 2026-04-05
 */
public interface ISalaryTemplateService extends IService<SalaryTemplate> {

    /**
     * 获取组织的工资模板
     * @param orgId 组织ID
     * @param positionLevel 职级
     * @return 工资模板
     */
    SalaryTemplate getTemplateByPositionLevel(Long orgId, String positionLevel);

    /**
     * 创建或更新工资模板
     * @param salaryTemplate 工资模板信息
     * @return 模板结果
     */
    SalaryTemplate saveOrUpdateTemplate(SalaryTemplate salaryTemplate);

    /**
     * 获取组织的所有工资模板
     * @param orgId 组织ID
     * @return 模板列表
     */
    List<SalaryTemplate> getTemplatesByOrgId(Long orgId);

    /**
     * 激活工资模板
     * @param templateId 模板ID
     * @return 激活结果
     */
    boolean activateTemplate(Long templateId);

    /**
     * 删除工资模板
     * @param templateId 模板ID
     * @return 删除结果
     */
    boolean deleteTemplate(Long templateId);

}