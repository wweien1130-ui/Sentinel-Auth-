package com.example.demo.Controller;

import com.example.demo.Entity.AttendanceRule;
import com.example.demo.Service.IAttendanceRuleService;
import com.example.demo.response.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 考勤规则控制器
 * </p>
 *
 * @author author
 * @since 2026-04-05
 */
@Tag(name = "企业端-考勤规则管理", description = "考勤规则相关接口")
@RestController
@RequestMapping("/enterprise/attendance-rule")
public class
C_AttendanceRuleController {

    @Autowired
    private IAttendanceRuleService attendanceRuleService;

    @Operation(summary = "获取激活的考勤规则", description = "获取企业当前激活的考勤规则")
    @GetMapping("/active")
    public R<AttendanceRule> getActiveRule(@RequestParam Long orgId) {
        AttendanceRule rule = attendanceRuleService.getActiveRule(orgId);
        return R.data(rule);
    }

    @Operation(summary = "保存考勤规则", description = "创建或更新考勤规则")
    @PostMapping("/save")
    public R<AttendanceRule> saveRule(@RequestBody AttendanceRule attendanceRule) {
        AttendanceRule rule = attendanceRuleService.saveOrUpdateRule(attendanceRule);
        return R.data(rule);
    }

    @Operation(summary = "获取规则列表", description = "获取企业的所有考勤规则")
    @GetMapping("/list")
    public R<List<AttendanceRule>> getRuleList(@RequestParam Long orgId) {
        List<AttendanceRule> rules = attendanceRuleService.getRulesByOrgId(orgId);
        return R.data(rules);
    }

    @Operation(summary = "激活考勤规则", description = "激活指定的考勤规则")
    @PostMapping("/activate")
    public R<Boolean> activateRule(@RequestParam Long ruleId) {
        boolean result = attendanceRuleService.activateRule(ruleId);
        return R.data(result);
    }

    @Operation(summary = "删除考勤规则", description = "删除指定的考勤规则")
    @DeleteMapping("/{ruleId}")
    public R<Boolean> deleteRule(@PathVariable Long ruleId) {
        boolean result = attendanceRuleService.deleteRule(ruleId);
        return R.data(result);
    }

}