package com.example.demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.entity.OperationLog;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;


public interface OperationLogService extends IService<OperationLog> {
    PageInfo<OperationLog> queryPageList(OperationLog operationLog, Integer pageNum, Integer pageSize);

    boolean clearAll();

    Boolean ExportToExcel(OperationLog operationLog, Integer pageNum, Integer pageSize, HttpServletResponse response);
}
