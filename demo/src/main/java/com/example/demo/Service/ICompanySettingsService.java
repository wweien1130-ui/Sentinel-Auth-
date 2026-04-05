package com.example.demo.Service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.Entity.CompanySettings;

import java.util.Map;

/**
 * <p>
 * 企业设置服务接口
 * </p>
 *
 * @author author
 * @since 2026-04-05
 */
public interface ICompanySettingsService extends IService<CompanySettings> {

    /**
     * 获取企业设置
     * @param orgId 组织ID
     * @param settingKey 设置键
     * @return 设置值
     */
    String getSettingValue(Long orgId, String settingKey);

    /**
     * 设置企业配置
     * @param orgId 组织ID
     * @param settingKey 设置键
     * @param settingValue 设置值
     * @param description 描述
     * @return 设置结果
     */
    CompanySettings setSetting(Long orgId, String settingKey, String settingValue, String description);

    /**
     * 获取企业所有设置
     * @param orgId 组织ID
     * @return 设置映射
     */
    Map<String, String> getAllSettings(Long orgId);

}
