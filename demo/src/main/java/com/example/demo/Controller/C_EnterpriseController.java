package com.example.demo.Controller;

import com.example.demo.Entity.AttendanceRecord;
import com.example.demo.Service.IDepartmentsService;
import com.example.demo.Service.impl.AttendanceRecordServiceImpl;
import com.example.demo.Service.impl.LeaveApplicationServiceImpl;
import com.example.demo.Service.impl.UsersServiceImpl;
import com.example.demo.response.R;
import io.swagger.models.auth.In;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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


}
