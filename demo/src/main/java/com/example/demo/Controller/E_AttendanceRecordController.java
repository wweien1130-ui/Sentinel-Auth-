package com.example.demo.Controller;

import cn.dev33.satoken.stp.StpUtil;
import com.example.demo.Entity.AttendanceRecord;
import com.example.demo.Service.IAttendanceRecordService;
import com.example.demo.response.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;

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

    @Operation(summary = "打卡", description = "员工上下班打卡")
    @PostMapping("/check-in-out")
    public R<AttendanceRecord> checkInOut(@RequestParam String checkType) {
        Long userId = Long.parseLong(StpUtil.getLoginIdAsString());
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
