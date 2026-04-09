package com.example.demo.Service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.Entity.OperationLog;
import com.example.demo.Mapper.OperationLogMapper;
import com.example.demo.Service.OperationLogService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

@Service
@Slf4j
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper,OperationLog> implements OperationLogService {

//    @Resource
//    private  OperationLogService operationLogService;

//    public OperationLogServiceImpl(OperationLogService operationLogService) {
//        this.operationLogService = operationLogService;
//    }

    @Autowired
    private  OperationLogMapper operationLogMapper;

    @Override
    public PageInfo<OperationLog> queryPageList(OperationLog operationLog, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<OperationLog> queryWrapper
                = new LambdaQueryWrapper<>();

        //创建查询条件
        JudgeNull(operationLog, queryWrapper);
        queryWrapper.orderByDesc(OperationLog::getOperationTime);
        PageHelper.startPage(pageNum,pageSize);



        List<OperationLog> list = this.list(queryWrapper);
        PageInfo<OperationLog> pageInfo = new PageInfo<>(list);
        return pageInfo;
    }

    @Override
    public boolean clearAll() {
        try {
            operationLogMapper.truncateTable();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public Boolean ExportToExcel(OperationLog operationLog, Integer pageNum, Integer pageSize, HttpServletResponse response) {
        try {
            log.info("导出操作日志，查询条件：{}，页码：{}，页大小：{}", operationLog, pageNum, pageSize);

            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("UTF-8");
            String fileName = "操作日志_" + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".xlsx";
            response.setHeader("Content-disposition", "attachment; filename*=utf-8''" + java.net.URLEncoder.encode(fileName, "UTF-8"));

            // 构建查询条件
            LambdaQueryWrapper<OperationLog> queryWrapper = new LambdaQueryWrapper<>();

            JudgeNull(operationLog, queryWrapper);

            // 按操作时间降序排列
            queryWrapper.orderByDesc(OperationLog::getOperationTime);

            // 如果页码和页大小有效，则分页查询，否则查询所有数据
            if (pageNum != null && pageSize != null && pageNum > 0 && pageSize > 0) {
                PageHelper.startPage(pageNum, pageSize);
            }

            List<OperationLog> logList = this.list(queryWrapper);

            // 使用EasyExcel导出
            com.alibaba.excel.EasyExcel.write(response.getOutputStream(), OperationLog.class)
                    .sheet("操作日志")
                    .doWrite(logList);

            return true;
        } catch (Exception e) {
            log.error("导出操作日志失败", e);
            return false;
        }
    }

    private static void JudgeNull(OperationLog operationLog, LambdaQueryWrapper<OperationLog> queryWrapper) {
        if(operationLog != null){
            //操作人查询
            if(operationLog.getOperator() != null && !operationLog.getOperator().trim().isEmpty()){
                queryWrapper.like(OperationLog::getOperator, operationLog.getOperator().trim());
            }

            if(operationLog.getModule() != null && !operationLog.getModule().trim().isEmpty()){
                queryWrapper.like(OperationLog::getModule, operationLog.getModule().trim());
            }

            if(operationLog.getOperationType() != null && !operationLog.getOperationType().trim().isEmpty()){
                queryWrapper.like(OperationLog::getOperationType, operationLog.getOperationType().trim());
            }

            if(operationLog.getStatus() != null && !operationLog.getStatus().trim().isEmpty()){
                queryWrapper.like(OperationLog::getStatus, operationLog.getStatus().trim());
            }

            // 时间范围查询
            if(operationLog.getStartTime() != null) {
                queryWrapper.ge(OperationLog::getOperationTime, operationLog.getStartTime());
            }
            if(operationLog.getEndTime() != null) {
                queryWrapper.le(OperationLog::getOperationTime, operationLog.getEndTime());
            }
        }
    }

    @Override
    public List<OperationLog> getRecentLogs(Integer limit) {
        LambdaQueryWrapper<OperationLog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(OperationLog::getOperationTime);
        if (limit != null && limit > 0) {
            queryWrapper.last("LIMIT " + limit);
        }
        return this.list(queryWrapper);
    }
}