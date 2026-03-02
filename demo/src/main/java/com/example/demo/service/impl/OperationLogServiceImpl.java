package com.example.demo.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.entity.OperationLog;
import com.example.demo.mapper.OperationLogMapper;
import com.example.demo.response.R;
import com.example.demo.service.OperationLogService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper,OperationLog> implements OperationLogService {

//    @Resource
//    private  OperationLogService operationLogService;

//    public OperationLogServiceImpl(OperationLogService operationLogService) {
//        this.operationLogService = operationLogService;
//    }

    @Resource
    private  OperationLogMapper operationLogMapper;

    @Override
    public PageInfo<OperationLog> queryPageList(OperationLog operationLog, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<OperationLog> queryWrapper
                = new LambdaQueryWrapper<>();

        //创建查询条件
        if(operationLog != null){

            //操作人查询
            if(operationLog.getOperator() != null
            && !operationLog.getOperator().trim().isEmpty()){
                queryWrapper.like(OperationLog::getOperator,operationLog.getOperator().trim());
            }

            if(operationLog.getModule()!=null
            &&!operationLog.getModule().trim().isEmpty()){
                queryWrapper.like(OperationLog::getModule,operationLog.getModule().trim());
            }

            if(operationLog.getOperationType()!=null
            && !operationLog.getOperationType().trim().isEmpty()){
                queryWrapper.like(OperationLog::getOperationType,operationLog.getOperationType().trim());
            }

            if(operationLog.getStatus()!=null
            &&!operationLog.getStatus().trim().isEmpty()){
                queryWrapper.like(OperationLog::getStatus,operationLog.getStatus().trim());
            }

            queryWrapper.orderByDesc(OperationLog::getOperationTime);

            PageHelper.startPage(pageNum,pageSize);
            List<OperationLog> list = this.list(queryWrapper);
            PageInfo<OperationLog> pageInfo = new PageInfo<>(list);
            return pageInfo;
        }
        return null;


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


}
