package com.example.demo.Controller;


import com.example.demo.DTO.SystemDTO.BackUpDTO.BackUpMagageDTO;
import com.example.demo.DTO.SystemDTO.BackUpDTO.BackUpSettingDTO;
import com.example.demo.DTO.SystemDTO.SystemBasicDTO.SystemBasicDTO;
import com.example.demo.DTO.SystemDTO.SystemLogDTO.LogSearchDTO;
import com.example.demo.Entity.SystemLogs;
import com.example.demo.response.R;
import com.example.demo.Service.ISystemSettingsService;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 系统设置表 前端控制器
 * </p>
 *
 * @author author
 * @since 2026-03-07
 */
@RestController
@RequestMapping("/admin/system")
public class SystemSettingsController {

    @Autowired
    private ISystemSettingsService systemSettingsService;

    /**
     * 获取基础设置
     * **/
    @GetMapping("/basicSettings")
    public R<SystemBasicDTO> getBasicSettings(){
        SystemBasicDTO bs = systemSettingsService.getBasicSettings();
        return R.data(bs);

    }

    /**
     * 保存基础设置
     * **/
    @PostMapping("/saveBasicSettings")
    public R<Void>  saveBasicSettings(@RequestBody SystemBasicDTO s){
        systemSettingsService.saveBasicSettings(s);
        return R.success();
    }


    /**
     * 获取备份设置
     * **/
    @GetMapping("/backupSettings")
    public R<BackUpSettingDTO> getBackupSettings(){
        BackUpSettingDTO bs = systemSettingsService.getBackupSettings();
        return R.data(bs);
    }

    /**
     * 保存备份设置
     * **/
    @PostMapping("/saveBackupSettings")
    public R<Void> saveBackupSettings(@RequestBody BackUpSettingDTO bs){
        systemSettingsService.saveBackupSettings(bs);
        return R.success("保存成功");
    }


    /**
     * 创建备份
     */
    @PostMapping("/createBackup")
    public R<Void> createBackup(@RequestBody BackUpSettingDTO bs){
        try {
            systemSettingsService.createBackup(bs);
            return R.success("备份创建成功");
        } catch (Exception e) {
            return R.fail("备份创建失败: " + e.getMessage());
        }
    }

    /**
     * 清理备份
     * **/
    @PostMapping("/deleteBackup")
    public R<Void> deleteBackup(@RequestBody Map<String,String> params){
        String fileName = params.get("fileName");
        systemSettingsService.deleteBackup(fileName);
        return R.success("备份删除成功");
    }

    /***
     * 获取备份列表
     * 返回值:
     * */
    @GetMapping("/backupList")
    public R<List<BackUpMagageDTO>> backupList() {
        List<BackUpMagageDTO> backUpMagageDTOList = systemSettingsService.backupList();
        return R.data(backUpMagageDTOList);
    }


    /**
     * 获取系统日志列表
     * **/
    @GetMapping("/logs")
    public R<PageInfo<LogSearchDTO>> getLogs(@RequestParam int pageNum, @RequestParam int pageSize){
        PageInfo<LogSearchDTO> pageInfo = systemSettingsService.getLogs(pageNum, pageSize);
        return R.data(pageInfo);
    }


    /**
     * 搜索日志
     * 返回值:
     * **/

    @PostMapping("/searchLogs")
    public R<PageInfo<LogSearchDTO>>  searchLogs(
            @RequestBody LogSearchDTO logSearchDTO,
            @RequestParam int pageNum, @RequestParam int pageSize){
        PageInfo<LogSearchDTO> pageInfo = systemSettingsService.searchLogs(logSearchDTO, pageNum, pageSize);
        return R.data(pageInfo);
    }

}