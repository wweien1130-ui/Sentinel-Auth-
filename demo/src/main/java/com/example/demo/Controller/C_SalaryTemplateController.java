package com.example.demo.Controller;

import com.example.demo.Entity.SalaryTemplate;
import com.example.demo.Service.ISalaryTemplateService;
import com.example.demo.response.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 工资模板控制器
 * </p>
 *
 * @author author
 * @since 2026-04-05
 */
@Tag(name = "企业端-工资模板管理", description = "工资模板相关接口")
@RestController
@RequestMapping("/enterprise/salary-template")
public class C_SalaryTemplateController {

    @Autowired
    private ISalaryTemplateService salaryTemplateService;

    @Operation(summary = "获取工资模板", description = "获取企业指定职级的工资模板")
    @GetMapping("/get")
    public R<SalaryTemplate> getTemplate(@RequestParam Long orgId, @RequestParam String positionLevel) {
        SalaryTemplate template = salaryTemplateService.getTemplateByPositionLevel(orgId, positionLevel);
        return R.data(template);
    }

    @Operation(summary = "保存工资模板", description = "创建或更新工资模板")
    @PostMapping("/save")
    public R<SalaryTemplate> saveTemplate(@RequestBody SalaryTemplate salaryTemplate) {
        SalaryTemplate template = salaryTemplateService.saveOrUpdateTemplate(salaryTemplate);
        return R.data(template);
    }

    @Operation(summary = "获取模板列表", description = "获取企业的所有工资模板")
    @GetMapping("/list")
    public R<List<SalaryTemplate>> getTemplateList(@RequestParam Long orgId) {
        List<SalaryTemplate> templates = salaryTemplateService.getTemplatesByOrgId(orgId);
        return R.data(templates);
    }

    @Operation(summary = "激活工资模板", description = "激活指定的工资模板")
    @PostMapping("/activate")
    public R<Boolean> activateTemplate(@RequestParam Long templateId) {
        boolean result = salaryTemplateService.activateTemplate(templateId);
        return R.data(result);
    }

    @Operation(summary = "删除工资模板", description = "删除指定的工资模板")
    @DeleteMapping("/{templateId}")
    public R<Boolean> deleteTemplate(@PathVariable Long templateId) {
        boolean result = salaryTemplateService.deleteTemplate(templateId);
        return R.data(result);
    }

}