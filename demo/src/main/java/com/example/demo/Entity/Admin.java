package com.example.demo.Entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("users")
@Schema(description = "管理员信息实体")
public class Admin {

    /**
     * 主键id
     * 说明：
     * - 数据库如果是自增主键 (AUTO_INCREMENT)，这里应使用 IdType.AUTO
     * - 原来使用 ASSIGN_UUID 搭配 Long 类型，会出现
     *   "The current ID generation strategy does not support: class java.lang.Long" 警告，
     *   且插入后 id 仍然为 null，导致业务判断认为创建失败
     * **/
    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键ID",example = "1")
    private Long id;

    /**
     *  用户名
     * **/
    @Schema(description = "用户名",example = "admin")
    @TableField("username")
    private String username;

    /**
     * 密码
     * **/
    @TableField("userpwd")
    @Schema(description = "密码",example = "123456")
    private String userpwd;

    /**
     * 姓名
     * **/
    @Schema(description = "姓名",example = "张三")
    private String name;

    /**
     * 性别
     * **/
    @Schema(description = "性别",example = "男")
    private String sex;

    /**
     *电话
     * **/
    @Schema(description = "电话",example = "13111111111")
    private String tel;

    /**
     * 头像
     * **/
    @Schema(description = "头像",example = "adsdawf.png")
    private String headurl;

    /**
     * 邮箱
     * **/
    @Schema(description = "邮箱")
    @TableField("email")
    private String email;

    /**
     * 出生日期
     * **/
    @Schema(description = "出生日期")
    @TableField("birth_date")
    private LocalDate birthDate;

    /**
     * 部门ID
     * **/
    @Schema(description = "部门ID")
    @TableField("department_id")
    private Long departmentId;

    /**
     * 职位ID
     * **/
    @Schema(description = "职位ID")
    @TableField("position_id")
    private Long positionId;

    /**
     * 状态：0-禁用，1-启用
     * **/
    @Schema(description = "状态：0-禁用，1-启用", example = "1")
    @TableField("status")
    private Integer status;

    /**
     * 是否管理员：0-否，1-是
     * **/
    @Schema(description = "是否管理员：0-否，1-是", example = "1")
    @TableField("is_admin")
    private Integer isAdmin;

    /**
     * 最后登录时间
     * **/
    @Schema(description = "最后登录时间")
    @TableField("last_login_time")
    private LocalDateTime lastLoginTime;

    /**
     * 最后登录IP
     * **/
    @Schema(description = "最后登录IP")
    @TableField("last_login_ip")
    private String lastLoginIp;

    /**
     * 登录次数
     * **/
    @Schema(description = "登录次数")
    @TableField("login_count")
    private Integer loginCount;

    /**
     * 创建时间
     * **/
    @Schema(description = "创建时间")
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     * **/
    @Schema(description = "更新时间")
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}