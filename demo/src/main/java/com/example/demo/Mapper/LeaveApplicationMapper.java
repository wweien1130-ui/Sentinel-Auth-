package com.example.demo.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.Entity.LeaveApplication;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 请假申请Mapper接口
 * </p>
 *
 * @author author
 * @since 2026-04-05
 */
@Mapper
public interface LeaveApplicationMapper extends BaseMapper<LeaveApplication> {

}
