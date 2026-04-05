-- 员工端表结构

-- 考勤记录表
CREATE TABLE IF NOT EXISTS `attendance_record` (
  `record_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '考勤ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `work_date` DATE NOT NULL COMMENT '工作日期',
  `check_in_time` TIME COMMENT '上班打卡时间',
  `check_out_time` TIME COMMENT '下班打卡时间',
  `status` VARCHAR(20) DEFAULT '正常' COMMENT '考勤状态：正常/迟到/早退/缺勤',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`record_id`),
  FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  UNIQUE KEY `uk_user_work_date` (`user_id`, `work_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤记录表';

-- 请假申请表
CREATE TABLE IF NOT EXISTS `leave_application` (
  `application_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '申请ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `leave_type` VARCHAR(20) NOT NULL COMMENT '请假类型：事假/病假/年假/调休',
  `start_date` DATE NOT NULL COMMENT '开始日期',
  `end_date` DATE NOT NULL COMMENT '结束日期',
  `reason` TEXT COMMENT '请假原因',
  `status` VARCHAR(20) DEFAULT '待审批' COMMENT '审批状态：待审批/已批准/已拒绝',
  `approver_id` BIGINT COMMENT '审批人ID',
  `approval_time` DATETIME COMMENT '审批时间',
  `approval_opinion` TEXT COMMENT '审批意见',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`application_id`),
  FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  FOREIGN KEY (`approver_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='请假申请表';

-- 工资条表
CREATE TABLE IF NOT EXISTS `salary_slip` (
  `slip_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '工资条ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `salary_month` DATE NOT NULL COMMENT '工资月份',
  `base_salary` DECIMAL(10,2) NOT NULL COMMENT '基本工资',
  `bonus` DECIMAL(10,2) DEFAULT 0.00 COMMENT '奖金',
  `allowance` DECIMAL(10,2) DEFAULT 0.00 COMMENT '津贴',
  `deduction` DECIMAL(10,2) DEFAULT 0.00 COMMENT '扣除',
  `total` DECIMAL(10,2) NOT NULL COMMENT '实发工资',
  `status` VARCHAR(20) DEFAULT '未发放' COMMENT '状态：未发放/已发放',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`slip_id`),
  FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  UNIQUE KEY `uk_user_salary_month` (`user_id`, `salary_month`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工资条表';

-- 企业端表结构

-- 企业设置表
CREATE TABLE IF NOT EXISTS `company_settings` (
  `setting_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '设置ID',
  `org_id` BIGINT NOT NULL COMMENT '组织ID',
  `setting_key` VARCHAR(50) NOT NULL COMMENT '设置键',
  `setting_value` TEXT COMMENT '设置值',
  `description` VARCHAR(200) COMMENT '描述',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`setting_id`),
  FOREIGN KEY (`org_id`) REFERENCES `organization` (`id`),
  UNIQUE KEY `uk_org_setting_key` (`org_id`, `setting_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='企业设置表';

-- 考勤规则表
CREATE TABLE IF NOT EXISTS `attendance_rule` (
  `rule_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '规则ID',
  `org_id` BIGINT NOT NULL COMMENT '组织ID',
  `work_start_time` TIME DEFAULT '09:00:00' COMMENT '上班时间',
  `work_end_time` TIME DEFAULT '18:00:00' COMMENT '下班时间',
  `late_tolerance` INT DEFAULT 10 COMMENT '迟到容忍分钟',
  `early_leave_tolerance` INT DEFAULT 10 COMMENT '早退容忍分钟',
  `overtime_start_time` TIME DEFAULT '18:30:00' COMMENT '加班开始时间',
  `is_active` TINYINT DEFAULT 1 COMMENT '是否启用：1-启用，0-禁用',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`rule_id`),
  FOREIGN KEY (`org_id`) REFERENCES `organization` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤规则表';

-- 工资模板表
CREATE TABLE IF NOT EXISTS `salary_template` (
  `template_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '模板ID',
  `org_id` BIGINT NOT NULL COMMENT '组织ID',
  `position_level` VARCHAR(20) NOT NULL COMMENT '职级',
  `base_salary` DECIMAL(10,2) NOT NULL COMMENT '基本工资',
  `allowance` DECIMAL(10,2) DEFAULT 0.00 COMMENT '津贴',
  `description` VARCHAR(200) COMMENT '描述',
  `is_active` TINYINT DEFAULT 1 COMMENT '是否启用：1-启用，0-禁用',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`template_id`),
  FOREIGN KEY (`org_id`) REFERENCES `organization` (`id`),
  UNIQUE KEY `uk_org_position_level` (`org_id`, `position_level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工资模板表';
