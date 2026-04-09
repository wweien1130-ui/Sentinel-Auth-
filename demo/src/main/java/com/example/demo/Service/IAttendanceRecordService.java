package com.example.demo.Service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.Entity.AttendanceRecord;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 考勤记录服务接口
 * </p>
 *
 * @author author
 * @since 2026-04-05
 */
public interface IAttendanceRecordService extends IService<AttendanceRecord> {

    /**
     * 打卡
     * @param userId 用户ID
     * @param checkType 打卡类型：in-上班，out-下班
     * @return 打卡结果
     */
    AttendanceRecord checkInOut(Long userId, String checkType);

    /**
     * 获取用户某月的考勤记录
     * @param userId 用户ID
     * @param year 年份
     * @param month 月份
     * @return 考勤记录列表
     */
    List<AttendanceRecord> getAttendanceByMonth(Long userId, int year, int month);

    /**
     * 获取用户指定日期的考勤记录
     * @param userId 用户ID
     * @param date 日期
     * @return 考勤记录
     */
    AttendanceRecord getAttendanceByDate(Long userId, LocalDate date);

    /**
     * 获取用户最近活动
     * @param userId 用户ID
     * @return 最近活动列表
     */
    List<Map<String, Object>> getRecentActivities(Long userId);

    Double getAttendanceRate();

}
