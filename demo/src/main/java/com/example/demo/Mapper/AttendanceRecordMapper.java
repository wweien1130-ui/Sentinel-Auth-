package com.example.demo.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.Entity.AttendanceRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 考勤记录Mapper接口
 * </p>
 *
 * @author author
 * @since 2026-04-05
 */
@Mapper
public interface AttendanceRecordMapper extends BaseMapper<AttendanceRecord> {

}
