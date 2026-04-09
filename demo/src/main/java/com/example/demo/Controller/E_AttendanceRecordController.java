package com.example.demo.Controller;

import cn.dev33.satoken.stp.StpUtil;
import com.example.demo.Entity.AttendanceRecord;
import com.example.demo.Entity.AttendanceRule;
import com.example.demo.Service.IAttendanceRecordService;
import com.example.demo.Service.IAttendanceRuleService;
import com.example.demo.response.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 考勤记录控制器
 * </p>
 *
 * @author author
 * @since 2026-04-05
 */
@Tag(name = "员工端-考勤管理", description = "考勤记录相关接口")
@RestController
@RequestMapping("/employee/attendance")
public class E_AttendanceRecordController {

    @Autowired
    private IAttendanceRecordService attendanceRecordService;

    @Autowired
    private IAttendanceRuleService attendanceRuleService;

    @Operation(summary = "获取考勤规则和打卡状态", description = "获取当前考勤规则及是否可以打卡")
    @GetMapping("/rule-status")
    public R<Map<String, Object>> getAttendanceRuleStatus() {
        Long userId = Long.parseLong(StpUtil.getLoginIdAsString());
        
        AttendanceRule rule = attendanceRuleService.getActiveRule(1L);
        if (rule == null) {
            rule = new AttendanceRule();
            rule.setWorkStartTime(LocalTime.of(9, 0));
            rule.setWorkEndTime(LocalTime.of(18, 0));
            rule.setLateTolerance(10);
            rule.setEarlyLeaveTolerance(10);
        }
        
        LocalTime now = LocalTime.now();
        LocalTime workStart = rule.getWorkStartTime();
        LocalTime workEnd = rule.getWorkEndTime();
        
        Map<String, Object> result = new HashMap<>();
        result.put("workStartTime", workStart.toString());
        result.put("workEndTime", workEnd.toString());
        result.put("lateTolerance", rule.getLateTolerance());
        result.put("earlyLeaveTolerance", rule.getEarlyLeaveTolerance());
        
        LocalDate today = LocalDate.now();
        AttendanceRecord record = attendanceRecordService.getAttendanceByDate(userId, today);
        
        boolean canCheckIn = false;
        boolean canCheckOut = false;
        String message = "";
        
        if (record == null) {
            LocalTime checkInEnd = workStart.plusMinutes(rule.getLateTolerance() != null ? rule.getLateTolerance() : 10);
            if (now.isBefore(checkInEnd) || now.equals(checkInEnd)) {
                canCheckIn = true;
                message = "可以打卡上班";
            } else if (now.isAfter(checkInEnd)) {
                canCheckIn = false;
                message = "不在规定时间，无法打卡";
            }
        } else if (record.getCheckInTime() != null && record.getCheckOutTime() == null) {
            if (now.isAfter(workEnd) || now.equals(workEnd)) {
                canCheckOut = true;
                message = "可以打卡下班";
            } else {
                canCheckOut = false;
                message = "未到下班时间";
            }
        } else if (record.getCheckInTime() != null && record.getCheckOutTime() != null) {
            canCheckIn = false;
            canCheckOut = false;
            message = "今日已完成打卡";
        }
        
        result.put("canCheckIn", canCheckIn);
        result.put("canCheckOut", canCheckOut);
        result.put("message", message);
        result.put("hasCheckIn", record != null && record.getCheckInTime() != null);
        result.put("hasCheckOut", record != null && record.getCheckOutTime() != null);
        
        return R.data(result);
    }

    @Operation(summary = "打卡", description = "员工上下班打卡")
    @PostMapping("/check-in-out")
    public R<AttendanceRecord> checkInOut(@RequestParam String checkType) {
        Long userId = Long.parseLong(StpUtil.getLoginIdAsString());
        
        AttendanceRule rule = attendanceRuleService.getActiveRule(1L);
        if (rule == null) {
            rule = new AttendanceRule();
            rule.setWorkStartTime(LocalTime.of(9, 0));
            rule.setWorkEndTime(LocalTime.of(18, 0));
            rule.setLateTolerance(10);
            rule.setEarlyLeaveTolerance(10);
        }
        
        LocalTime now = LocalTime.now();
        
        if ("in".equals(checkType)) {
            LocalTime checkInEnd = rule.getWorkStartTime().plusMinutes(rule.getLateTolerance() != null ? rule.getLateTolerance() : 10);
            if (now.isAfter(checkInEnd)) {
                return R.fail("不在规定时间，无法打卡上班");
            }
        } else if ("out".equals(checkType)) {
            if (now.isBefore(rule.getWorkEndTime())) {
                return R.fail("未到下班时间，无法打卡下班");
            }
        }
        
        AttendanceRecord record = attendanceRecordService.checkInOut(userId, checkType);
        return R.data(record);
    }

    @Operation(summary = "获取月度考勤", description = "获取用户某月的考勤记录")
    @GetMapping("/monthly")
    public R<List<AttendanceRecord>> getMonthlyAttendance(@RequestParam int year, @RequestParam int month) {
        Long userId = Long.parseLong(StpUtil.getLoginIdAsString());
        List<AttendanceRecord> records = attendanceRecordService.getAttendanceByMonth(userId, year, month);
        return R.data(records);
    }

    @Operation(summary = "获取当日考勤", description = "获取用户当天的考勤记录")
    @GetMapping("/today")
    public R<AttendanceRecord> getTodayAttendance() {
        Long userId = Long.parseLong(StpUtil.getLoginIdAsString());
        AttendanceRecord record = attendanceRecordService.getAttendanceByDate(userId, LocalDate.now());
        return R.data(record);
    }

    @Operation(summary = "获取指定日期考勤", description = "获取用户指定日期的考勤记录")
    @GetMapping("/by-date")
    public R<AttendanceRecord> getAttendanceByDate(@RequestParam String date) {
        Long userId = Long.parseLong(StpUtil.getLoginIdAsString());
        LocalDate localDate = LocalDate.parse(date);
        AttendanceRecord record = attendanceRecordService.getAttendanceByDate(userId, localDate);
        return R.data(record);
    }

}