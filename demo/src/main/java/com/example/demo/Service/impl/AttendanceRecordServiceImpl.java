package com.example.demo.Service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.Entity.AttendanceRecord;
import com.example.demo.Entity.AttendanceRule;
import com.example.demo.Mapper.AttendanceRecordMapper;
import com.example.demo.Service.IAttendanceRecordService;
import com.example.demo.Service.IAttendanceRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 考勤记录服务实现
 * </p>
 *
 * @author author
 * @since 2026-04-05
 */
@Service
public class AttendanceRecordServiceImpl extends ServiceImpl<AttendanceRecordMapper, AttendanceRecord> implements IAttendanceRecordService {

    @Autowired
    private IAttendanceRuleService attendanceRuleService;

    @Override
    @Transactional
    public AttendanceRecord checkInOut(Long userId, String checkType) {
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        // 查找今天的考勤记录
        AttendanceRecord record = getOne(new LambdaQueryWrapper<AttendanceRecord>()
                .eq(AttendanceRecord::getUserId, userId)
                .eq(AttendanceRecord::getWorkDate, today)
                .last("LIMIT 1"));



        if (record == null) {
            record = new AttendanceRecord();
            record.setUserId(userId);
            record.setWorkDate(today);

        }
        record.setCreatedAt(LocalDateTime.now());
        // 打卡
        if ("in".equals(checkType)) {
            record.setCheckInTime(now);
        } else if ("out".equals(checkType)) {
            record.setCheckOutTime(now);
        }



        // 计算考勤状态
        calculateStatus(record);
        record.setUpdatedAt(LocalDateTime.now());

        saveOrUpdate(record);
        return record;
    }

    @Override
    public List<AttendanceRecord> getAttendanceByMonth(Long userId, int year, int month) {
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.plusMonths(1).minusDays(1);

        return list(new LambdaQueryWrapper<AttendanceRecord>()
                .eq(AttendanceRecord::getUserId, userId)
                .between(AttendanceRecord::getWorkDate, startDate, endDate)
                .orderByAsc(AttendanceRecord::getWorkDate));
    }

    @Override
    public AttendanceRecord getAttendanceByDate(Long userId, LocalDate date) {
        AttendanceRecord record = getOne(new LambdaQueryWrapper<AttendanceRecord>()
                .eq(AttendanceRecord::getUserId, userId)
                .eq(AttendanceRecord::getWorkDate, date)
                .last("LIMIT 1"));
        
        if (record != null && date.equals(LocalDate.now())) {
            updateAbsenceAndEarlyLeave(record);
        }
        
        return record;
    }

    @Override
    public List<Map<String, Object>> getRecentActivities(Long userId) {
        List<Map<String,Object>> activities = new ArrayList<>();

        LocalDate today = LocalDate.now();
        List<AttendanceRecord> records = this.list(
                new LambdaQueryWrapper<AttendanceRecord>()
                        .eq(AttendanceRecord::getUserId, userId)
                        .between(AttendanceRecord::getWorkDate, today.minusDays(7), today)
                        .orderByDesc(AttendanceRecord::getWorkDate)
        );

        for (AttendanceRecord record : records) {
            if (record.getCheckInTime() != null || record.getCheckOutTime() != null) {
                Map<String, Object> activity = new HashMap<>();
                activity.put("time", record.getWorkDate().toString());
                
                if (record.getCheckInTime() != null && record.getCheckOutTime() != null) {
                    activity.put("type", "success");
                    activity.put("content", "完成考勤打卡");
                } else if (record.getCheckInTime() != null) {
                    activity.put("type", "warning");
                    activity.put("content", "已上班打卡");
                }
                
                activities.add(activity);
            }
        }
        
        return activities;
    }

    private void updateAbsenceAndEarlyLeave(AttendanceRecord record) {
        AttendanceRule rule = attendanceRuleService.getActiveRule(1L);
        if (rule == null) {
            rule = new AttendanceRule();
            rule.setWorkStartTime(LocalTime.of(9, 0));
            rule.setWorkEndTime(LocalTime.of(18, 0));
            rule.setLateTolerance(10);
            rule.setEarlyLeaveTolerance(10);
        }
        
        LocalTime now = LocalTime.now();
        LocalTime workEnd = rule.getWorkEndTime();
        
        if (record.getCheckInTime() != null && record.getCheckOutTime() == null) {
            if (now.isAfter(workEnd) || now.equals(workEnd)) {
                LocalTime earliestEndTime = workEnd.minusMinutes(rule.getEarlyLeaveTolerance() != null ? rule.getEarlyLeaveTolerance() : 10);
                if (now.isAfter(earliestEndTime)) {
                    record.setStatus("早退");
                    record.setUpdatedAt(LocalDateTime.now());
                    updateById(record);
                }
            }
        }
    }

    @Override
    public Double getAttendanceRate() {
        LocalDate today = LocalDate.now();
        
        List<AttendanceRecord> todayRecords = list(new LambdaQueryWrapper<AttendanceRecord>()
                .eq(AttendanceRecord::getWorkDate, today));
        
        if (todayRecords.isEmpty()) {
            return 0.0;
        }
        
        long normalCount = todayRecords.stream()
                .filter(r -> "正常".equals(r.getStatus()))
                .count();
        
        return (double) normalCount / todayRecords.size();
    }

    /**
     * 计算考勤状态
     */
    private void calculateStatus(AttendanceRecord record) {
        // 获取组织的考勤规则（这里简化处理，实际应该根据用户所属组织获取）
        AttendanceRule rule = attendanceRuleService.getActiveRule(1L);
        if (rule == null) {
            // 使用默认规则
            rule = new AttendanceRule();
            rule.setWorkStartTime(LocalTime.of(9, 0));
            rule.setWorkEndTime(LocalTime.of(18, 0));
            rule.setLateTolerance(10);
            rule.setEarlyLeaveTolerance(10);
        }

        LocalTime workStart = rule.getWorkStartTime();
        LocalTime workEnd = rule.getWorkEndTime();
        int lateTolerance = rule.getLateTolerance();
        int earlyLeaveTolerance = rule.getEarlyLeaveTolerance();

        LocalTime checkIn = record.getCheckInTime();
        LocalTime checkOut = record.getCheckOutTime();

        // 计算允许的最晚上班时间和最早下班时间
        LocalTime latestStartTime = workStart.plusMinutes(lateTolerance);
        LocalTime earliestEndTime = workEnd.minusMinutes(earlyLeaveTolerance);

        if (checkIn == null && checkOut == null) {
            record.setStatus("缺勤");
        } else if (checkIn == null) {
            record.setStatus("缺勤");
        } else if (checkOut == null) {
            // 只打卡上班，还未下班
            if (checkIn.isAfter(latestStartTime)) {
                record.setStatus("迟到");
            } else {
                record.setStatus("正常");
            }
        } else {
            // 上下班都打卡，先判断是否同时存在迟到和早退
            boolean isLate = checkIn.isAfter(latestStartTime);
            boolean isEarlyLeave = checkOut.isBefore(earliestEndTime);
            
            if (isLate && isEarlyLeave) {
                record.setStatus("迟到早退");
            } else if (isLate) {
                record.setStatus("迟到");
            } else if (isEarlyLeave) {
                record.setStatus("早退");
            } else {
                record.setStatus("正常");
            }
        }
    }

}