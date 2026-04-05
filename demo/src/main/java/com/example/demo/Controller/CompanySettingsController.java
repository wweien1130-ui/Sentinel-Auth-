package com.example.demo.Controller;

import com.example.demo.Entity.CompanySettings;
import com.example.demo.Service.ICompanySettingsService;
import com.example.demo.response.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * <p>
 * 企业设置控制器
 * </p>
 *
 * @author author
 * @since 2026-04-05
 */
@Tag(name = "企业端-设置管理", description = "企业设置相关接口")
@RestController
@RequestMapping("/enterprise/settings")
public class CompanySettingsController {

    @Autowired
    private ICompanySettingsService companySettingsService;

    @Operation(summary = "获取企业设置", description = "获取企业的特定设置值")
    @GetMapping("/get")
    public R<String> getSetting(@RequestParam Long orgId, @RequestParam String settingKey) {
        String value = companySettingsService.getSettingValue(orgId, settingKey);
        return R.data(value);
    }

    @Operation(summary = "设置企业配置", description = "设置企业的配置项")
    @PostMapping("/set")
    public R<CompanySettings> setSetting(@RequestParam Long orgId, @RequestParam String settingKey, @RequestParam String settingValue, @RequestParam(required = false) String description) {
        CompanySettings setting = companySettingsService.setSetting(orgId, settingKey, settingValue, description);
        return R.data(setting);
    }

    @Operation(summary = "获取所有设置", description = "获取企业的所有设置")
    @GetMapping("/all")
    public R<Map<String, String>> getAllSettings(@RequestParam Long orgId) {
        Map<String, String> settings = companySettingsService.getAllSettings(orgId);
        return R.data(settings);
    }

}
