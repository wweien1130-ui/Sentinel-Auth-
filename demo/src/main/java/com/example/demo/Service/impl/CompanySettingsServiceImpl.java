package com.example.demo.Service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.Entity.CompanySettings;
import com.example.demo.Mapper.CompanySettingsMapper;
import com.example.demo.Service.ICompanySettingsService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 企业设置服务实现
 * </p>
 *
 * @author author
 * @since 2026-04-05
 */
@Service
public class CompanySettingsServiceImpl extends ServiceImpl<CompanySettingsMapper, CompanySettings> implements ICompanySettingsService {

    @Override
    public String getSettingValue(Long orgId, String settingKey) {
        CompanySettings setting = getOne(new LambdaQueryWrapper<CompanySettings>()
                .eq(CompanySettings::getOrgId, orgId)
                .eq(CompanySettings::getSettingKey, settingKey)
                .last("LIMIT 1"));
        return setting != null ? setting.getSettingValue() : null;
    }

    @Override
    public CompanySettings setSetting(Long orgId, String settingKey, String settingValue, String description) {
        CompanySettings setting = getOne(new LambdaQueryWrapper<CompanySettings>()
                .eq(CompanySettings::getOrgId, orgId)
                .eq(CompanySettings::getSettingKey, settingKey)
                .last("LIMIT 1"));

        if (setting == null) {
            setting = new CompanySettings();
            setting.setOrgId(orgId);
            setting.setSettingKey(settingKey);
            setting.setCreatedAt(LocalDateTime.now());
        }

        setting.setSettingValue(settingValue);
        setting.setDescription(description);
        setting.setUpdatedAt(LocalDateTime.now());

        saveOrUpdate(setting);
        return setting;
    }

    @Override
    public Map<String, String> getAllSettings(Long orgId) {
        List<CompanySettings> settings = list(new LambdaQueryWrapper<CompanySettings>()
                .eq(CompanySettings::getOrgId, orgId));

        Map<String, String> settingMap = new HashMap<>();
        for (CompanySettings setting : settings) {
            settingMap.put(setting.getSettingKey(), setting.getSettingValue());
        }

        return settingMap;
    }

}
