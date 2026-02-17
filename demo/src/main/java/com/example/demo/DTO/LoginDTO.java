package com.example.demo.DTO;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class LoginDTO {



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
     * 验证码id
     * **/
    @Schema(description = "验证码id",example = "abc123def456")
    private String captureId;
    /**
     * 验证码图片
     * **/
    @Schema(description = "验证码图片",example = "abcd")
    private String captcha;

    /**
     * 验证码密钥
     * **/
    @Schema(description = "验证码密钥",example = "")
    private String token;

}
