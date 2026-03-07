package com.example.demo.Service;

import com.example.demo.DTO.SystemDTO.BackUpDTO.BackUpSettingDTO;
import com.example.demo.DTO.SystemDTO.SystemBasicDTO.SystemBasicDTO;
import com.example.demo.Entity.SystemSettings;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 系统设置表 服务类
 * </p>
 *
 * @author author
 * @since 2026-03-07
 */
public interface ISystemSettingsService  extends IService<SystemSettings> {


    SystemBasicDTO getBasicSettings();

    void saveBasicSettings(SystemBasicDTO s);

    BackUpSettingDTO getBackupSettings();

    void saveBackupSettings(BackUpSettingDTO bs);
}
