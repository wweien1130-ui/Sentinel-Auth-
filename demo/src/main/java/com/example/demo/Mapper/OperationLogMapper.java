package com.example.demo.Mapper;

import com.example.demo.Entity.OperationLog;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

/**
 * <p>
 * 操作日志表 Mapper 接口
 * </p>
 *
 * @author author
 * @since 2026-03-07
 */
@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {
    
    /**
     * 清空操作日志表
     */
    @Update("TRUNCATE TABLE operation_log")
    void truncateTable();
}