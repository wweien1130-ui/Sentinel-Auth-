package com.example.demo.Service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.Entity.AttendanceRule;
import com.example.demo.Mapper.AttendanceRuleMapper;
import com.example.demo.Service.IAttendanceRuleService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 考勤规则服务实现
 * </p>
 *
 * @author author
 * @since 2026-04-05
 */
@Service
public class AttendanceRuleServiceImpl extends ServiceImpl<AttendanceRuleMapper, AttendanceRule> implements IAttendanceRuleService {

    @Override
    public AttendanceRule getActiveRule(Long orgId) {
        return getOne(new LambdaQueryWrapper<AttendanceRule>()
                .eq(AttendanceRule::getOrgId, orgId)
                .eq(AttendanceRule::getIsActive, 1)
                .last("LIMIT 1"));
    }

    @Override
    public AttendanceRule saveOrUpdateRule(AttendanceRule attendanceRule) {
        if (attendanceRule.getRuleId() == null) {
            attendanceRule.setCreatedAt(LocalDateTime.now());
        }
        attendanceRule.setUpdatedAt(LocalDateTime.now());

        saveOrUpdate(attendanceRule);
        return attendanceRule;
    }

    @Override
    public List<AttendanceRule> getRulesByOrgId(Long orgId) {
        return list(new LambdaQueryWrapper<AttendanceRule>()
                .eq(AttendanceRule::getOrgId, orgId)
                .orderByDesc(AttendanceRule::getCreatedAt));
    }

    @Override
    public boolean activateRule(Long ruleId) {
        // 先将所有规则设置为非激活状态
        AttendanceRule rule = getById(ruleId);
        if (rule == null) {
            return false;
        }

        // 批量更新该组织的所有规则为非激活
        List<AttendanceRule> rules = list(new LambdaQueryWrapper<AttendanceRule>()
                .eq(AttendanceRule::getOrgId, rule.getOrgId()));
        for (AttendanceRule r : rules) {
            r.setIsActive(0);
            r.setUpdatedAt(LocalDateTime.now());
            updateById(r);
        }

        // 将当前规则设置为激活状态
        rule.setIsActive(1);
        rule.setUpdatedAt(LocalDateTime.now());
        return updateById(rule);
    }

    @Override
    public boolean deleteRule(Long ruleId) {
        return removeById(ruleId);
    }

}