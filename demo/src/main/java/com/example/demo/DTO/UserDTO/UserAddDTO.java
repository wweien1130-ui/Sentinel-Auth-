package com.example.demo.DTO.UserDTO;


import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)

public class UserAddDTO {
    /**
     * 用户名
     */
    @TableField("username")
    private String username;

    /**
     * 密码
     */
    @TableField("userpwd")
    private String userpwd;

//    @TableField(exist = false)
//    private String confirmPassword;

    /**
     * 真实姓名
     */
    @TableField("name")
    private String name;

    /**
     * 性别
     */
    @TableField("sex")
    private String sex;

    /**
     * 手机号
     */
    @TableField("tel")
    private String tel;

    /**
     * 头像URL
     */
    @TableField("headurl")
    private String headurl;


    // 用于接收前端传递的ID（在添加时不使用，但在编辑时有用）
    private Long id;

    // 确认密码字段，用于验证
    @TableField(exist = false)
    private String confirmPassword;


}
