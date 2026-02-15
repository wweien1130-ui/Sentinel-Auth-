package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("users")
@Schema(description = "管理员信息实体")
public class Admin {

    /**
     * 主键id
     * **/
    @TableId(type = IdType.ASSIGN_UUID)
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
}
