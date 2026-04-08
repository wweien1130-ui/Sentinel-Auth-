package com.example.demo.Controller;

import cn.dev33.satoken.stp.StpUtil;
import com.example.demo.Entity.SalarySlip;
import com.example.demo.Service.ISalarySlipService;
import com.example.demo.response.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * <p>
 * 工资条控制器
 * </p>
 *
 * @author author
 * @since 2026-04-05
 */
@Tag(name = "员工端-工资管理", description = "工资条相关接口")
@RestController
@RequestMapping("/employee/salary")
public class E_SalarySlipController {

    @Autowired
    private ISalarySlipService salarySlipService;

    @Operation(summary = "获取我的工资条", description = "获取用户指定月份的工资条")
    @GetMapping("/get-by-month")
    public R<SalarySlip> getSalaryByMonth(@RequestParam String month) {
        Long userId = Long.parseLong(StpUtil.getLoginIdAsString());
        LocalDate salaryMonth = LocalDate.parse(month);
        SalarySlip slip = salarySlipService.getSalarySlipByMonth(userId, salaryMonth);
        if (slip == null) {
            // 如果工资条不存在，生成一个
            slip = salarySlipService.generateSalarySlip(userId, salaryMonth);
        }
        return R.data(slip);
    }

    @Operation(summary = "获取工资条列表", description = "获取用户一段时间内的工资条列表")
    @GetMapping("/list")
    public R<List<SalarySlip>> getSalaryList(@RequestParam String startMonth, @RequestParam String endMonth) {
        Long userId = Long.parseLong(StpUtil.getLoginIdAsString());
        LocalDate start = LocalDate.parse(startMonth);
        LocalDate end = LocalDate.parse(endMonth);
        List<SalarySlip> slips = salarySlipService.getUserSalarySlips(userId, start, end);
        return R.data(slips);
    }

    @Operation(summary = "生成工资条", description = "为用户生成指定月份的工资条")
    @PostMapping("/generate")
    public R<SalarySlip> generateSalarySlip(@RequestParam String month) {
        Long userId = Long.parseLong(StpUtil.getLoginIdAsString());
        LocalDate salaryMonth = LocalDate.parse(month);
        SalarySlip slip = salarySlipService.generateSalarySlip(userId, salaryMonth);
        return R.data(slip);
    }

}
