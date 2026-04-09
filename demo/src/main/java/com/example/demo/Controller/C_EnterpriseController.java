package com.example.demo.Controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.Entity.AttendanceRecord;
import com.example.demo.Service.IDepartmentsService;
import com.example.demo.Service.impl.AttendanceRecordServiceImpl;
import com.example.demo.Service.impl.LeaveApplicationServiceImpl;
import com.example.demo.Service.impl.UsersServiceImpl;
import com.example.demo.response.R;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/enterprise")
public class C_EnterpriseController {

    @Autowired
    private UsersServiceImpl usersServiceImpl;

    @Autowired
    private IDepartmentsService departmentsService;

    @Autowired
    private AttendanceRecordServiceImpl attendanceRecordServiceImpl;

    @Autowired
    private LeaveApplicationServiceImpl leaveApplicationService;


    @Operation(summary = "获取员工数量",description = "获取企业员工数量")
    @GetMapping("/employee/count")
    public R<Integer> getEmployeeCount() {
        return R.data(usersServiceImpl.list().size());
    }

    @Operation(summary = "获取部门数量",description = "获取企业部门数量")
    @GetMapping("/department/count")
    public R<Integer> getDepartmentCount() {
        return R.data(departmentsService.list().size());
    }

    @Operation(summary = "今日考勤率",description = "获取企业今日考勤率")
    @GetMapping("/attendance/today")
    public R<Double> getTodayAttendance() {
        return R.data( attendanceRecordServiceImpl.getAttendanceRate());
    }

    @Operation(summary = "待审批请假数量",description = "获取企业待审批请假数量")
    @GetMapping("/leave/count")
    public R<Integer> getLeaveCount() {
        return R.data(leaveApplicationService.getLeaveCount());
    }

    @Operation(summary = "获取考勤统计数据",description = "获取企业本月考勤统计数据")
    @GetMapping("/attendance/stats")
    public R<Map<String, Object>> getAttendanceStats(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        
        if (year == null) year = LocalDate.now().getYear();
        if (month == null) month = LocalDate.now().getMonthValue();

        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.plusMonths(1).minusDays(1);

        List<AttendanceRecord> records = attendanceRecordServiceImpl.list(
                new LambdaQueryWrapper<AttendanceRecord>()
                        .between(AttendanceRecord::getWorkDate, startDate, endDate)
        );

        int normal = 0, late = 0, earlyLeave = 0, absent = 0;
        int totalEmployees = usersServiceImpl.list().size();
        int workDays = (int) java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;

        for (AttendanceRecord record : records) {
            String status = record.getStatus();
            if (status == null) continue;
            if ("正常".equals(status)) normal++;
            else if ("迟到".equals(status)) late++;
            else if ("早退".equals(status)) earlyLeave++;
            else if ("迟到早退".equals(status)) {
                late++;
                earlyLeave++;
            }
            else if ("缺勤".equals(status)) absent++;
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("normal", normal);
        stats.put("late", late);
        stats.put("earlyLeave", earlyLeave);
        stats.put("absent", absent);
        stats.put("totalEmployees", totalEmployees);
        stats.put("workDays", workDays);
        stats.put("checkedRecords", records.size());
        
        double rate = records.size() > 0 ? (double) normal / records.size() * 100 : 0.0;
        stats.put("attendanceRate", String.format("%.2f", rate));

        return R.data(stats);
    }


}