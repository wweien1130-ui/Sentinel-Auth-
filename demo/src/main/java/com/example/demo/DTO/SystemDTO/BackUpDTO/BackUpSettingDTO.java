package com.example.demo.DTO.SystemDTO.BackUpDTO;

import com.example.demo.DTO.SystemDTO.SystemBasicDTO.SystemBasicDTO;
import com.example.demo.Entity.SystemSettings;
import lombok.Data;
import org.springframework.beans.BeanUtils;

@Data
public class BackUpSettingDTO {
    /**
     * 自动备份（1=启用，0=禁用）
     */
    private Boolean autoBackup;

    /**
     * 备份周期（daily/weekly/monthly）
     */
    private String backupCycle;

    /**
     * 保留备份数
     */
    private Integer keepBackups;

    /**
     * 备份路径
     */
    private String backupPath;


    public static BackUpSettingDTO fromEntity(SystemSettings s) {
        BackUpSettingDTO backUpSettingDTO = new BackUpSettingDTO();
        BeanUtils.copyProperties(s, backUpSettingDTO);
        return backUpSettingDTO;
    }

    public static SystemSettings fromDTO(BackUpSettingDTO s) {
        SystemSettings systemSettings = new SystemSettings();
        BeanUtils.copyProperties(s, systemSettings);
        return systemSettings;
    }
}