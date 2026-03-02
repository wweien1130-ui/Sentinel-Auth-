package com.example.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.OperationLog;
import org.apache.ibatis.annotations.Update;

public interface OperationLogMapper extends BaseMapper<OperationLog> {

    // 在OperationLogMapper接口中添加
    @Update("TRUNCATE TABLE operation_log")
    void truncateTable();
}
