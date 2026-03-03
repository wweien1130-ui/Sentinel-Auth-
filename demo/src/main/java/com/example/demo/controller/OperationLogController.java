package com.example.demo.controller;

import com.example.demo.entity.OperationLog;
import com.example.demo.response.R;
import com.example.demo.response.ResponseCode;
import com.example.demo.service.OperationLogService;
import com.github.pagehelper.PageInfo;
import com.mysql.cj.log.Log;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@Tag(name = "操作日志管理")
@RequestMapping("/log")
@Slf4j
public class OperationLogController {

    @Resource
    private OperationLogService operationLogService;

    @Operation(summary = "分页查询操作日志")
    @GetMapping("/queryPageList")
    public R<PageInfo<OperationLog>> queryPageList(@ModelAttribute OperationLog operationLog,
                                                   @RequestParam Integer pageNum,
                                                   @RequestParam Integer pageSize){

        try {
            log.info("查询操作日志，查询条件：{}，页码：{}，页大小：{}",operationLog,pageNum,pageSize);
            PageInfo<OperationLog> pageInfo = operationLogService.queryPageList(operationLog,pageNum,pageSize);
            return R.data(pageInfo);
        } catch (Exception e) {
            log.error(e.getMessage());
            return R.fail(e.getMessage());
        }

    }


    @Operation(summary = "根据ID删除操作日志")
    @DeleteMapping("/delete/{id}")
    public R<Void> delete(@PathVariable Long id){
        operationLogService.removeById(id);
        return R.success();
    }

    @Operation(summary = "批量删除操作日志")
    @DeleteMapping("/batchDelete")
    public R<Void> batchDelete(@RequestBody List<Long> ids){
        log.info("批量删除操作日志，IDs：{}",ids);
        if(ids == null || ids.isEmpty()){
            return R.fail(ResponseCode.ERROR.getCode(),"ID列表不能为空");
        }

        operationLogService.removeByIds(ids);
        return R.success();
    }

    @Operation(summary = "删除所有操作日志")
    @DeleteMapping("/clearAll")
    public R<Void> clearAll(){
        boolean result = operationLogService.clearAll();
        return result ? R.success() : R.fail(ResponseCode.ERROR.getCode(),"删除所有操作日志失败");
    }

    @Operation(summary = "根据ID查询操作日志")
    @GetMapping("/detail/{id}")
    public R<OperationLog> detail(@PathVariable Long id){
        log.info("根据ID查询操作日志，ID：{}",id);
        OperationLog operationLog = operationLogService.getById(id);
        if(operationLog == null){
            return R.fail(ResponseCode.ERROR.getCode(),"操作日志不存在");
        }
        return R.data(operationLog);
    }


     @Operation(summary = "导出操作日志")
    @PostMapping("/export")
    public void exportLogs(
            @RequestBody (required = false) OperationLog operationLog,
            @RequestParam(defaultValue = "1")Integer pageNum,
            @RequestParam(defaultValue = "1000") Integer pageSize,
            javax.servlet.http.HttpServletResponse response){

        Boolean result =  operationLogService.ExportToExcel(operationLog,pageNum,pageSize,response);
        if(result){
            log.info(ResponseCode.EXPORT_SUCCESS.getMessage());
        }else{
            log.error(ResponseCode.EXPORT_ERROR.getMessage());
        }
     }

}
