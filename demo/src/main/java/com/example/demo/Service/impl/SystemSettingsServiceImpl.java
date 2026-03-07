package com.example.demo.Service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.demo.DTO.SystemDTO.BackUpDTO.BackUpSettingDTO;
import com.example.demo.DTO.SystemDTO.SystemBasicDTO.EmailSettingsDTO;
import com.example.demo.DTO.SystemDTO.SystemBasicDTO.StorageSettingsDTO;
import com.example.demo.DTO.SystemDTO.SystemBasicDTO.SystemBasicDTO;
import com.example.demo.DTO.SystemDTO.SystemBasicDTO.SystemInfoDTO;
import com.example.demo.Entity.SystemSettings;
import com.example.demo.Mapper.SystemSettingsMapper;
import com.example.demo.Service.ISystemSettingsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.exception.BussinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * <p>
 * 系统设置表 服务实现类
 * </p>
 *
 * @author author
 * @since 2026-03-07
 */
@Service
@Slf4j
public class SystemSettingsServiceImpl extends ServiceImpl<SystemSettingsMapper, SystemSettings> implements ISystemSettingsService {


    /**
     * 获取基础设置
     * **/
    @Override
    public SystemBasicDTO getBasicSettings() {
        try {
            LambdaQueryWrapper<SystemSettings> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.select(
                    // 系统信息
                    SystemSettings::getSystemName,
                    SystemSettings::getSystemVersion,
                    SystemSettings::getSystemDescription,
                    SystemSettings::getCopyright,
                    // 邮件设置
                    SystemSettings::getSmtpServer,
                    SystemSettings::getSmtpPort,
                    SystemSettings::getFromEmail,
                    SystemSettings::getEmailPassword,
                    SystemSettings::getSslEnabled,
                    // 存储设置
                    SystemSettings::getFileStoragePath,
                    SystemSettings::getMaxFileSize,
                    SystemSettings::getAllowedFileTypes
            )
                    .orderByDesc(SystemSettings::getId)
                    .last("limit 1")

            ;

            SystemSettings systemSettings = getOne(queryWrapper);

            if (systemSettings != null) {
                SystemInfoDTO systemInfoDTO = SystemInfoDTO.fromEntity(systemSettings);
                EmailSettingsDTO emailSettingsDTO = EmailSettingsDTO.fromEntity(systemSettings);
                StorageSettingsDTO storageSettingsDTO = StorageSettingsDTO.fromEntity(systemSettings);

                SystemBasicDTO systemBasicDTO = SystemBasicDTO.fromDTO(systemInfoDTO, emailSettingsDTO, storageSettingsDTO);
                return systemBasicDTO;
            } else {
                // 返回默认设置
                return getDefaultBasic();
            }
        } catch (Exception e) {
            log.error("获取系统设置失败", e);
            // 返回默认设置作为兜底
            return getDefaultBasic();
        }
    }

    /**
     * 保存基础设置
     * **/
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveBasicSettings(SystemBasicDTO s) {
        LegalWrite(s);

        try {

            SystemSettings ss = new SystemSettings();

            // 将SystemBasicDTO的属性赋值给SystemSettings实体
            ss = SystemBasicDTO.toEntity(ss, s);


            // 检查是否已有系统设置记录
            LambdaQueryWrapper<SystemSettings> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.orderByDesc(SystemSettings::getId).last("LIMIT 1");

            SystemSettings ExistOrNo = getOne(queryWrapper);
            if (ExistOrNo != null) {
                // 更新已存在的记录
                ss.setId(ExistOrNo.getId());
                updateById(ss);
                log.info("成功更新记录");
            }
            else{
                //保存SystemSettings实体
                save(ss);
                log.info("成功保存记录");
            }
        } catch (Exception e) {
            log.warn("出现异常");
            throw new BussinessException(e.getMessage());
        }


    }

    /**
     * 获取备份设置
     * **/
    @Override
    public BackUpSettingDTO getBackupSettings() {
        LambdaQueryWrapper<SystemSettings> queryWrapper
                = new LambdaQueryWrapper<>();

        queryWrapper.orderByDesc(SystemSettings::getId)
                .last("limit 1");

        SystemSettings s = getOne(queryWrapper);

        if(s == null){
            return getDefaultBackUp();
        }else{
            return  BackUpSettingDTO.fromEntity(s);
        }

    }


    /**
     * 保存备份设置
     * **/
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveBackupSettings(BackUpSettingDTO bs) {
        if(bs.getBackupPath() == null || bs.getBackupPath().isEmpty()){
            throw new BussinessException("请输入备份路径");
        }
        SystemSettings ss = new SystemSettings();
        ss = BackUpSettingDTO.fromDTO(bs);


        LambdaQueryWrapper<SystemSettings> queryWrapper
                =new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(SystemSettings::getId).last("limit 1");
        SystemSettings ExistOrNo = getOne(queryWrapper);
        if(ExistOrNo != null){
            ss.setId(ExistOrNo.getId());
            updateById(ss);
        }else{
            save(ss);
        }

    }

    /**
     * 获取默认设置
     * **/
    private SystemBasicDTO getDefaultBasic()  {
        SystemInfoDTO systemInfo = new SystemInfoDTO();
        systemInfo.setSystemName("企业级权限管理系统");
        systemInfo.setSystemVersion("2.0.0");
        systemInfo.setSystemDescription("基于Spring Boot + Vue的企业级权限管理系统");
        systemInfo.setCopyright("© 2026 企业级权限管理系统                版权所有");

        EmailSettingsDTO emailSettings = new EmailSettingsDTO();
        emailSettings.setSmtpServer("");
        emailSettings.setSmtpPort(25);
        emailSettings.setFromEmail("");
        emailSettings.setEmailPassword("");
        emailSettings.setSslEnabled(true);

        StorageSettingsDTO storageSettings = new StorageSettingsDTO();
        storageSettings.setFileStoragePath("./uploads");
        storageSettings.setMaxFileSize(100);
        storageSettings.setAllowedFileTypes("jpg,png,gif               ,pdf,doc,docx,xls,xlsx");

        return SystemBasicDTO.fromDTO(systemInfo, emailSettings, storageSettings);
    }

    /**
     * 获取默认备份设置
     * **/
    private BackUpSettingDTO  getDefaultBackUp(){
        BackUpSettingDTO backUpSettingDTO = new BackUpSettingDTO();
        backUpSettingDTO.setAutoBackup(true);
        backUpSettingDTO.setBackupCycle("daily");
        backUpSettingDTO.setKeepBackups(7);
        backUpSettingDTO.setBackupPath("./backups");
        return backUpSettingDTO;

    }


    /**
     * 检查系统设置是否合法
     * **/
    private void LegalWrite(SystemBasicDTO s){
        if (s.getSystem().getSystemName() == null) {
            throw new BussinessException("请输入系统名称");
        }
        if(s.getSystem().getSystemVersion() == null) {
            throw new BussinessException("请输入系统版本");
        }

        if(s.getEmail().getSmtpServer() == null) {
            throw new BussinessException("请输入SMTP服务器地址");
        }
        if(s.getEmail().getSmtpPort() == null) {
            throw new BussinessException("请输入SMTP端口");
        }
        if(s.getEmail().getFromEmail() == null) {
            throw new BussinessException("请输入邮箱地址");
        }

        if(s.getStorage().getFileStoragePath() == null) {
            throw  new BussinessException("请输入文件存储路径");
        }
        if(s.getStorage().getMaxFileSize() == null) {
            throw new BussinessException("请输入最大文件大小");
        }
    }



}