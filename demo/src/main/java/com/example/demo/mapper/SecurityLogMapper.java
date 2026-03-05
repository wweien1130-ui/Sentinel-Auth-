package com.example.demo.mapper;

import com.example.demo.entity.SecurityLog;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 安全日志表 Mapper 接口
 * </p>
 *
 * @author author
 * @since 2026-03-05
 */
@Mapper
public interface SecurityLogMapper extends BaseMapper<SecurityLog> {

}
