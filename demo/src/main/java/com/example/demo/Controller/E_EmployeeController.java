package com.example.demo.Controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.DTO.ChangePasswordDTO;
import com.example.demo.DTO.OrganizeDTO.DepartmentDTO;
import com.example.demo.DTO.UserDTO.UserListDTO;
import com.example.demo.Entity.AttendanceRecord;
import com.example.demo.Entity.Departments;
import com.example.demo.Entity.LeaveApplication;
import com.example.demo.Entity.Positions;
import com.example.demo.Entity.Users;
import com.example.demo.Service.IAttendanceRecordService;
import com.example.demo.Service.IDepartmentsService;
import com.example.demo.Service.ILeaveApplicationService;
import com.example.demo.Service.IPositionsService;
import com.example.demo.Service.IUsersService;
import com.example.demo.response.R;
import com.example.demo.response.ResponseCode;
import com.example.demo.util.PasswordUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@Tag(name = "员工端-用户中心", description = "员工端用户信息相关接口")
@RestController
@RequestMapping("/employee")
public class E_EmployeeController {

    @Autowired
    private IUsersService usersService;

    @Autowired
    private IAttendanceRecordService attendanceRecordService;

    @Autowired
    private ILeaveApplicationService leaveApplicationService;

    @Autowired
    private IDepartmentsService departmentsService;

    @Autowired
    private IPositionsService positionsService;

    @Autowired
    private PasswordUtil passwordUtil;

    @Operation(summary = "获取当前用户信息", description = "获取当前登录用户的基本信息")
    @GetMapping("/info")
    public R<Map<String, Object>> getCurrentUserInfo() {
        Long userId = Long.parseLong(StpUtil.getLoginIdAsString());
        Users user = usersService.getById(userId);

        Map<String, Object> result = new HashMap<>();
        if (user != null) {
            result.put("id", user.getId());
            result.put("username", user.getUsername());
            result.put("name", user.getName() != null ? user.getName() : user.getUsername());
            result.put("email", user.getEmail());
            result.put("tel", user.getTel());
            result.put("isAdmin", user.getIsAdmin());
            result.put("departmentId", user.getDepartmentId());
            if (user.getDepartmentId() != null) {
                DepartmentDTO departmentDTO = departmentsService.getById(user.getDepartmentId());
                result.put("departmentName", departmentDTO != null ? departmentDTO.getName() : "");
            } else {
                result.put("departmentName", "");
            }
        }
        return R.data(result);
    }

    @Operation(summary = "获取用户信息及活动", description = "获取当前登录用户信息和最近活动记录")
    @GetMapping("/profile")
    public R<Map<String, Object>> getUserProfile() {
        Long userId = Long.parseLong(StpUtil.getLoginIdAsString());
        
        Users user = usersService.getById(userId);
        Map<String, Object> result = new HashMap<>();
        if (user != null) {
            result.put("id", user.getId());
            result.put("username", user.getUsername());
            result.put("name", user.getName() != null ? user.getName() : user.getUsername());
            result.put("email", user.getEmail());
            result.put("tel", user.getTel());
            result.put("employeeId", user.getId());
            result.put("sex", user.getSex());
            result.put("createAt", user.getCreatedAt());
            result.put("headurl", user.getHeadurl());
            
            // 获取部门名称
            if (user.getDepartmentId() != null) {
                DepartmentDTO deptDto = departmentsService.getById(user.getDepartmentId());
                result.put("department", deptDto != null ? deptDto.getName() : "");
            } else {
                result.put("department", "");
            }
            
            // 获取职位名称
            if (user.getPositionId() != null) {
                com.example.demo.Entity.Positions position = positionsService.getById(user.getPositionId());
                result.put("position", position != null ? position.getName() : "");
            } else {
                result.put("position", "");
            }
        }
        
        // 获取最近活动
        List<Map<String, Object>> activities = new ArrayList<>();
        
        LocalDate today = LocalDate.now();
        List<AttendanceRecord> records = attendanceRecordService.list(
                new LambdaQueryWrapper<AttendanceRecord>()
                        .eq(AttendanceRecord::getUserId, userId)
                        .between(AttendanceRecord::getWorkDate, today.minusDays(7), today)
                        .orderByDesc(AttendanceRecord::getWorkDate)
        );

        for (AttendanceRecord record : records) {
            if (record.getCheckInTime() != null) {
                Map<String, Object> checkIn = new HashMap<>();
                checkIn.put("time", record.getWorkDate().toString());
                checkIn.put("type", "success");
                checkIn.put("content", "上班打卡: " + record.getCheckInTime());
                activities.add(checkIn);
            }
            if (record.getCheckOutTime() != null) {
                Map<String, Object> checkOut = new HashMap<>();
                checkOut.put("time", record.getWorkDate().toString());
                checkOut.put("type", "success");
                checkOut.put("content", "下班打卡: " + record.getCheckOutTime());
                activities.add(checkOut);
            }
        }

        List<LeaveApplication> leaves = leaveApplicationService.list(
                new LambdaQueryWrapper<LeaveApplication>()
                        .eq(LeaveApplication::getUserId, userId)
                        .orderByDesc(LeaveApplication::getCreatedAt)
                        .last("LIMIT 5")
        );

        for (LeaveApplication leave : leaves) {
            Map<String, Object> activity = new HashMap<>();
            activity.put("time", leave.getCreatedAt() != null ? leave.getCreatedAt().toLocalDate().toString() : "");
            activity.put("type", "info");
            activity.put("content", "请假申请: " + leave.getLeaveType() + " (" + leave.getStatus() + ")");
            activities.add(activity);
        }
        
        result.put("activities", activities);
        
        return R.data(result);
    }

    @Operation(summary = "获取考勤统计", description = "获取本月考勤统计数据")
    @GetMapping("/attendance-stats")
    public R<Map<String, Object>> getAttendanceStats(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        Long userId = Long.parseLong(StpUtil.getLoginIdAsString());

        if (year == null) year = LocalDate.now().getYear();
        if (month == null) month = LocalDate.now().getMonthValue();

        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.plusMonths(1).minusDays(1);

        List<AttendanceRecord> records = attendanceRecordService.list(
                new LambdaQueryWrapper<AttendanceRecord>()
                        .eq(AttendanceRecord::getUserId, userId)
                        .between(AttendanceRecord::getWorkDate, startDate, endDate)
        );

        int normal = 0, late = 0, earlyLeave = 0, absent = 0;
        double totalHours = 0;

        for (AttendanceRecord record : records) {
            String status = record.getStatus();
            if ("正常".equals(status)) normal++;
            else if ("迟到".equals(status)) late++;
            else if ("早退".equals(status)) earlyLeave++;
            else if ("缺勤".equals(status)) absent++;

            if (record.getCheckInTime() != null && record.getCheckOutTime() != null) {
                long minutes = java.time.Duration.between(record.getCheckInTime(), record.getCheckOutTime()).toMinutes();
                totalHours += minutes / 60.0;
            }
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("normal", normal);
        stats.put("late", late);
        stats.put("earlyLeave", earlyLeave);
        stats.put("absent", absent);
        stats.put("totalHours", String.format("%.1f", totalHours));
        stats.put("totalDays", records.size());

        return R.data(stats);
    }



    @Operation(summary = "获取最近活动",description = "获取用户最近考勤和请假记录")
    @GetMapping("/activities")
    public R<List<Map<String, Object>>> getRecentActivities() {
        Long userId = Long.parseLong(StpUtil.getLoginIdAsString());
        List<Map<String, Object>> activities = attendanceRecordService.getRecentActivities(userId);
        return R.data(activities);
    }


    @Operation(summary = "修改密码", description = "修改用户密码")
    @PostMapping("/change-password")
    public R<Void> changePasswordAPI (@RequestBody ChangePasswordDTO changePasswordDTO) {
        Long userId = Long.parseLong(StpUtil.getLoginIdAsString());
        Users user = usersService.getById(userId);
        //1.验证旧密码是否正确
        if(!passwordUtil.validatePassword(changePasswordDTO.getOldPassword(),user.getUserpwd())){
            return R.fail(ResponseCode.OLD_PASSWORD_ERROR);
        }

        //2.验证旧密码和新密码是否相同
        if(changePasswordDTO.getOldPassword().equals(changePasswordDTO.getNewPassword())){
            return R.fail(ResponseCode.NEW_PASSWORD_ERROR);
        }

        //3.插入新密码到数据库
        user.setUserpwd(passwordUtil.encodePassword(changePasswordDTO.getNewPassword()));
        usersService.updateById(user);
        return R.success(ResponseCode.PASSWORD_UPDATE_SUCCESS.getMessage());
    }


    @Operation(summary = "更新联系信息", description = "更新用户联系信息")
    @PostMapping("/update-contact")
    public R<Void> updateContactInfo (@RequestBody UserListDTO userListDTO) {
        Long userId = Long.parseLong(StpUtil.getLoginIdAsString());
        Users user = usersService.getById(userId);
        user.setTel(userListDTO.getTel());
        user.setEmail(userListDTO.getEmail());
        usersService.updateById(user);
        return R.success(ResponseCode.CONTACT_INFO_UPDATE_SUCCESS.getMessage());
    }

}