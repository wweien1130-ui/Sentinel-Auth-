package com.example.demo.Service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.Entity.AttendanceRule;

import java.util.List;

/**
 * <p>
 * 考勤规则服务接口
 * </p>
 *
 * @author author
 * @since 2026-04-05
 */
public interface IAttendanceRuleService extends IService<AttendanceRule> {

    /**
     * 获取组织的考勤规则
     * @param orgId 组织ID
     * @return 考勤规则
     */
    AttendanceRule getActiveRule(Long orgId);

    /**
     * 创建或更新考勤规则
     * @param attendanceRule 考勤规则信息
     * @return 规则结果
     */
    AttendanceRule saveOrUpdateRule(AttendanceRule attendanceRule);

    /**
     * 获取组织的所有考勤规则
     * @param orgId 组织ID
     * @return 规则列表
     */
    List<AttendanceRule> getRulesByOrgId(Long orgId);

    /**
     * 激活考勤规则
     * @param ruleId 规则ID
     * @return 激活结果
     */
    boolean activateRule(Long ruleId);

    /**
     * 删除考勤规则
     * @param ruleId 规则ID
     * @return 删除结果
     */
    boolean deleteRule(Long ruleId);

}