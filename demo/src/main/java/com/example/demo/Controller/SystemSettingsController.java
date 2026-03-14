package com.example.demo.Controller;


import com.example.demo.DTO.SystemDTO.BackUpDTO.BackUpMagageDTO;
import com.example.demo.DTO.SystemDTO.BackUpDTO.BackUpSettingDTO;
import com.example.demo.DTO.SystemDTO.SystemBasicDTO.SystemBasicDTO;
import com.example.demo.DTO.SystemDTO.SystemLogDTO.LogSearchDTO;
import com.example.demo.Entity.SystemLogs;
import com.example.demo.annotation.SystemLog;
import com.example.demo.annotation.SystemLogType;
import com.example.demo.response.R;
import com.example.demo.Service.ISystemSettingsService;
import com.github.pagehelper.PageInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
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
@Tag(name = "系统设置管理", description = "系统基础设置、备份设置、日志管理等功能")
@RestController
@RequestMapping("/admin/system")
@Slf4j
public class SystemSettingsController {

    @Autowired
    private ISystemSettingsService systemSettingsService;

    /**
     * 获取基础设置
     * **/
    @Operation(
        summary = "获取基础设置",
        description = "获取系统的当前基础设置信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "查询成功", 
                content = @Content(schema = @Schema(implementation = SystemBasicDTO.class))),
            @ApiResponse(responseCode = "500", description = "查询失败")
        }
    )
    @GetMapping("/basicSettings")
    public R<SystemBasicDTO> getBasicSettings(){
        SystemBasicDTO bs = systemSettingsService.getBasicSettings();
        return R.data(bs);

    }

    /**
     * 保存基础设置
     * **/
    @Operation(
        summary = "保存基础设置",
        description = "保存系统的基础设置信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "保存成功"),
            @ApiResponse(responseCode = "500", description = "保存失败")
        }
    )
    @Parameters({
        @Parameter(name = "s", description = "基础设置信息", required = true)
    })
    @PostMapping("/saveBasicSettings")
    @SystemLog(value = "修改基础设置", logType = SystemLogType.SYSTEM_SETTINGS)
    public R<Void>  saveBasicSettings(@RequestBody SystemBasicDTO s){
        systemSettingsService.saveBasicSettings(s);
        return R.success();
    }


    /**
     * 获取备份设置
     * **/
    @Operation(
        summary = "获取备份设置",
        description = "获取系统的当前备份设置信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "查询成功", 
                content = @Content(schema = @Schema(implementation = BackUpSettingDTO.class))),
            @ApiResponse(responseCode = "500", description = "查询失败")
        }
    )
    @GetMapping("/backupSettings")
    public R<BackUpSettingDTO> getBackupSettings(){
        BackUpSettingDTO bs = systemSettingsService.getBackupSettings();
        return R.data(bs);
    }

    /**
     * 保存备份设置
     * **/
    @Operation(
        summary = "保存备份设置",
        description = "保存系统的备份设置信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "保存成功"),
            @ApiResponse(responseCode = "500", description = "保存失败")
        }
    )
    @Parameters({
        @Parameter(name = "bs", description = "备份设置信息", required = true)
    })
    @PostMapping("/saveBackupSettings")
    @SystemLog(value = "保存备份设置", logType = SystemLogType.SYSTEM_SETTINGS)
    public R<Void> saveBackupSettings(@RequestBody BackUpSettingDTO bs){
        systemSettingsService.saveBackupSettings(bs);
        return R.success("保存成功");
    }


    /**
     * 创建备份
     */
    @Operation(
        summary = "创建备份",
        description = "根据设置创建系统备份",
        responses = {
            @ApiResponse(responseCode = "200", description = "创建成功"),
            @ApiResponse(responseCode = "500", description = "创建失败")
        }
    )
    @Parameters({
        @Parameter(name = "bs", description = "备份设置信息", required = true)
    })
    @PostMapping("/createBackup")
    @SystemLog(value = "创建系统备份", logType = SystemLogType.SYSTEM_SETTINGS)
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
    @Operation(
        summary = "删除备份",
        description = "根据文件名删除指定的备份文件",
        responses = {
            @ApiResponse(responseCode = "200", description = "删除成功"),
            @ApiResponse(responseCode = "500", description = "删除失败")
        }
    )
    @Parameters({
        @Parameter(name = "params", description = "参数（包含fileName）", required = true)
    })
    @PostMapping("/deleteBackup")
    @SystemLog(value = "删除备份文件", logType = SystemLogType.SYSTEM_SETTINGS)
    public R<Void> deleteBackup(@RequestBody Map<String,String> params){
        String fileName = params.get("fileName");
        systemSettingsService.deleteBackup(fileName);
        return R.success("备份删除成功");
    }

    /***
     * 获取备份列表
     * 返回值:
     * */
    @Operation(
        summary = "获取备份列表",
        description = "获取所有备份文件的列表信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "查询成功", 
                content = @Content(schema = @Schema(implementation = List.class))),
            @ApiResponse(responseCode = "500", description = "查询失败")
        }
    )
    @GetMapping("/backupList")
    public R<List<BackUpMagageDTO>> backupList() {
        List<BackUpMagageDTO> backUpMagageDTOList = systemSettingsService.backupList();
        return R.data(backUpMagageDTOList);
    }


    /**
     * 获取系统日志列表
     * **/
    @Operation(
        summary = "获取系统日志列表",
        description = "获取系统日志列表（分页）",
        responses = {
            @ApiResponse(responseCode = "200", description = "查询成功", 
                content = @Content(schema = @Schema(implementation = PageInfo.class))),
            @ApiResponse(responseCode = "500", description = "查询失败")
        }
    )
    @Parameters({
        @Parameter(name = "pageNum", description = "页码", required = true),
        @Parameter(name = "pageSize", description = "每页数量", required = true)
    })
    @GetMapping("/logs")
    public R<PageInfo<LogSearchDTO>> getLogs(@RequestParam int pageNum, @RequestParam int pageSize){
        PageInfo<LogSearchDTO> pageInfo = systemSettingsService.getLogs(pageNum, pageSize);
        return R.data(pageInfo);
    }


    /**
     * 搜索日志
     * 返回值:
     * **/

    @Operation(
        summary = "搜索日志",
        description = "根据条件搜索日志信息（分页）",
        responses = {
            @ApiResponse(responseCode = "200", description = "查询成功", 
                content = @Content(schema = @Schema(implementation = PageInfo.class))),
            @ApiResponse(responseCode = "500", description = "查询失败")
        }
    )
    @Parameters({
        @Parameter(name = "logSearchDTO", description = "搜索条件", required = true),
        @Parameter(name = "pageNum", description = "页码", required = false),
        @Parameter(name = "pageSize", description = "每页数量", required = false)
    })
    @PostMapping("/searchLogs")
    public R<PageInfo<LogSearchDTO>>  searchLogs(
            @RequestBody LogSearchDTO logSearchDTO,
            @RequestParam(defaultValue = "1") int pageNum, @RequestParam(defaultValue = "10") int pageSize){
        PageInfo<LogSearchDTO> pageInfo = systemSettingsService.searchLogs(logSearchDTO, pageNum, pageSize);
        return R.data(pageInfo);
    }

    /**
     * 获取系统日志列表
     * **/
    @Operation(
        summary = "获取系统日志列表",
        description = "获取系统日志列表（分页）",
        responses = {
            @ApiResponse(responseCode = "200", description = "查询成功", 
                content = @Content(schema = @Schema(implementation = PageInfo.class))),
            @ApiResponse(responseCode = "500", description = "查询失败")
        }
    )
    @Parameters({
        @Parameter(name = "pageNum", description = "页码", required = false),
        @Parameter(name = "pageSize", description = "每页数量", required = false)
    })
    @GetMapping("/systemLogs")
    public R<PageInfo<LogSearchDTO>> getSystemLogs(@RequestParam(defaultValue = "1") int pageNum, @RequestParam(defaultValue = "10") int pageSize){
        PageInfo<LogSearchDTO> pageInfo = systemSettingsService.getSystemLogs(pageNum, pageSize);
        return R.data(pageInfo);
    }

    /**
     * 搜索系统日志
     * **/
    @Operation(
        summary = "搜索系统日志",
        description = "根据条件搜索系统日志信息（分页）",
        responses = {
            @ApiResponse(responseCode = "200", description = "查询成功", 
                content = @Content(schema = @Schema(implementation = PageInfo.class))),
            @ApiResponse(responseCode = "500", description = "查询失败")
        }
    )
    @Parameters({
        @Parameter(name = "params", description = "搜索参数", required = true),
        @Parameter(name = "pageNum", description = "页码", required = false),
        @Parameter(name = "pageSize", description = "每页数量", required = false)
    })
    @PostMapping("/searchSystemLogs")
    public R<PageInfo<LogSearchDTO>> searchSystemLogs(
            @RequestBody Map<String, Object> params,
            @RequestParam(defaultValue = "1") int pageNum, @RequestParam(defaultValue = "10") int pageSize){
        PageInfo<LogSearchDTO> pageInfo = systemSettingsService.searchSystemLogs(params, pageNum, pageSize);
        return R.data(pageInfo);
    }

    /**
     * 导出系统日志
     * **/
    @Operation(
        summary = "导出系统日志",
        description = "导出系统日志为Excel文件",
        responses = {
            @ApiResponse(responseCode = "200", description = "导出成功"),
            @ApiResponse(responseCode = "500", description = "导出失败")
        }
    )
    @Parameters({
        @Parameter(name = "params", description = "导出参数", required = false),
        @Parameter(name = "pageNum", description = "页码", required = false),
        @Parameter(name = "pageSize", description = "每页数量", required = false)
    })
    @PostMapping("/exportSystemLogs")
    public void exportSystemLogs(
            @RequestBody(required = false) Map<String, Object> params,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "1000") int pageSize,
            HttpServletResponse response){
        try {
            // 将分页参数添加到params中
            if (params == null) {
                params = new java.util.HashMap<>();
            }
            params.put("pageNum", pageNum);
            params.put("pageSize", pageSize);
            
            byte[] data = systemSettingsService.exportSystemLogs(params);
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=system_logs.xlsx");
            response.getOutputStream().write(data);
        } catch (Exception e) {
            log.error("导出系统日志失败", e);
        }
    }

    /**
     * 清理系统日志
     * **/
    @Operation(
        summary = "清理系统日志",
        description = "清理指定天数前的系统日志",
        responses = {
            @ApiResponse(responseCode = "200", description = "清理成功"),
            @ApiResponse(responseCode = "500", description = "清理失败")
        }
    )
    @Parameters({
        @Parameter(name = "days", description = "天数", required = true)
    })
    @PostMapping("/cleanSystemLogs")
    public R<Void> cleanSystemLogs(@RequestParam int days){
        systemSettingsService.cleanSystemLogs(days);
        return R.success("系统日志清理成功");
    }

}