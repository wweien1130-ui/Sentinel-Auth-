package com.example.demo.Service;

import com.example.demo.DTO.SystemDTO.BackUpDTO.BackUpMagageDTO;
import com.example.demo.DTO.SystemDTO.BackUpDTO.BackUpSettingDTO;
import com.example.demo.DTO.SystemDTO.SystemBasicDTO.SystemBasicDTO;
import com.example.demo.DTO.SystemDTO.SystemLogDTO.LogSearchDTO;
import com.example.demo.Entity.SystemLogs;
import com.example.demo.Entity.SystemSettings;
import com.baomidou.mybatisplus.extension.service.IService;
import com.github.pagehelper.PageInfo;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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

    void deleteBackup(String fileName);

    List<BackUpMagageDTO> backupList();

    @Transactional(rollbackFor = Exception.class)
    void createBackup(BackUpSettingDTO backupSetting) throws Exception;

    PageInfo<LogSearchDTO> getLogs(int pageNum, int pageSize);

    PageInfo<LogSearchDTO> searchLogs(LogSearchDTO logSearchDTO, int pageNum, int pageSize);

    // 系统日志相关方法
    PageInfo<LogSearchDTO> getSystemLogs(int pageNum, int pageSize);

    PageInfo<LogSearchDTO> searchSystemLogs(java.util.Map<String, Object> params, int pageNum, int pageSize);

    byte[] exportSystemLogs(java.util.Map<String, Object> params);

    void cleanSystemLogs(int days);
}