package com.example.demo.Controller;

import com.example.demo.Entity.OperationLog;
import com.example.demo.response.R;
import com.example.demo.response.ResponseCode;
import com.example.demo.Service.OperationLogService;
import com.github.pagehelper.PageInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

@RestController
@Tag(name = "操作日志管理", description = "操作日志的查询、删除及导出管理")
@RequestMapping("/admin/log")
@Slf4j
public class OperationLogController {

    @Resource
    private OperationLogService operationLogService;

    @Operation(
        summary = "分页查询操作日志",
        description = "分页查询操作日志信息，支持多条件筛选",
        responses = {
            @ApiResponse(responseCode = "200", description = "查询成功", 
                content = @Content(schema = @Schema(implementation = PageInfo.class))),
            @ApiResponse(responseCode = "500", description = "查询失败")
        }
    )
    @Parameters({
        @Parameter(name = "operationLog", description = "查询条件", required = false),
        @Parameter(name = "pageNum", description = "页码", required = true),
        @Parameter(name = "pageSize", description = "每页数量", required = true)
    })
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


    @Operation(
        summary = "根据ID删除操作日志",
        description = "根据ID删除指定的操作日志信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "删除成功"),
            @ApiResponse(responseCode = "500", description = "删除失败")
        }
    )
    @Parameters({
        @Parameter(name = "id", description = "操作日志ID", required = true)
    })
    @DeleteMapping("/delete/{id}")
    public R<Void> delete(@PathVariable Long id){
        operationLogService.removeById(id);
        return R.success();
    }

    @Operation(
        summary = "批量删除操作日志",
        description = "根据ID列表批量删除操作日志信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "批量删除成功"),
            @ApiResponse(responseCode = "500", description = "批量删除失败")
        }
    )
    @Parameters({
        @Parameter(name = "ids", description = "操作日志ID列表", required = true)
    })
    @DeleteMapping("/batchDelete")
    public R<Void> batchDelete(@RequestBody List<Long> ids){
        log.info("批量删除操作日志，IDs：{}",ids);
        if(ids == null || ids.isEmpty()){
            return R.fail(ResponseCode.ERROR.getCode(),"ID列表不能为空");
        }

        operationLogService.removeByIds(ids);
        return R.success();
    }

    @Operation(
        summary = "删除所有操作日志",
        description = "删除所有操作日志信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "清空成功"),
            @ApiResponse(responseCode = "500", description = "清空失败")
        }
    )
    @DeleteMapping("/clearAll")
    public R<Void> clearAll(){
        boolean result = operationLogService.clearAll();
        return result ? R.success() : R.fail(ResponseCode.ERROR.getCode(),"删除所有操作日志失败");
    }

    @Operation(
        summary = "根据ID查询操作日志详情",
        description = "根据ID获取操作日志的详细信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "查询成功", 
                content = @Content(schema = @Schema(implementation = OperationLog.class))),
            @ApiResponse(responseCode = "500", description = "查询失败")
        }
    )
    @Parameters({
        @Parameter(name = "id", description = "操作日志ID", required = true)
    })
    @GetMapping("/detail/{id}")
    public R<OperationLog> detail(@PathVariable Long id){
        log.info("根据ID查询操作日志，ID：{}",id);
        OperationLog operationLog = operationLogService.getById(id);
        if(operationLog == null){
            return R.fail(ResponseCode.ERROR.getCode(),"操作日志不存在");
        }
        return R.data(operationLog);
    }


     @Operation(
        summary = "导出操作日志",
        description = "导出操作日志为Excel文件",
        responses = {
            @ApiResponse(responseCode = "200", description = "导出成功"),
            @ApiResponse(responseCode = "500", description = "导出失败")
        }
    )
    @Parameters({
        @Parameter(name = "operationLog", description = "查询条件", required = false),
        @Parameter(name = "pageNum", description = "页码", required = false ),
        @Parameter(name = "pageSize", description = "每页数量", required = false)
    })
    @PostMapping("/export")
    public void exportLogs(
            @RequestBody (required = false) OperationLog operationLog,
            @RequestParam(defaultValue = "1")Integer pageNum,
            @RequestParam(defaultValue = "1000") Integer pageSize,
            HttpServletResponse response){

        Boolean result =  operationLogService.ExportToExcel(operationLog,pageNum,pageSize,response);
        if(result){
            log.info(ResponseCode.EXPORT_SUCCESS.getMessage());
        }else{
            log.error(ResponseCode.EXPORT_ERROR.getMessage());
        }
     }

    @Operation(
        summary = "获取最近操作日志",
        description = "获取最近的系统操作日志记录",
        responses = {
            @ApiResponse(responseCode = "200", description = "查询成功",
                content = @Content(schema = @Schema(implementation = List.class))),
            @ApiResponse(responseCode = "500", description = "查询失败")
        }
    )
    @Parameters({
        @Parameter(name = "limit", description = "返回记录数，默认10", required = false)
    })
    @GetMapping("/recent")
    public R<List<OperationLog>> getRecentLogs(@RequestParam(defaultValue = "10") Integer limit){
        List<OperationLog> logs = operationLogService.getRecentLogs(limit);
        return R.data(logs);
    }

}