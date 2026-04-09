package com.example.demo.Service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.Entity.OperationLog;
import com.github.pagehelper.PageInfo;

import javax.servlet.http.HttpServletResponse;
import java.util.List;


public interface OperationLogService extends IService<OperationLog> {
    PageInfo<OperationLog> queryPageList(OperationLog operationLog, Integer pageNum, Integer pageSize);

    boolean clearAll();

    Boolean ExportToExcel(OperationLog operationLog, Integer pageNum, Integer pageSize, HttpServletResponse response);

    List<OperationLog> getRecentLogs(Integer limit);
}