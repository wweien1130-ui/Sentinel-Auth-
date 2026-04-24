package com.example.demo.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum ResponseCode {

    SUCCESS(200,"操作成功"),
    ERROR(500,"操作失败"),


    USERNAME_EXIST(400,"用户名已存在"),
    USERNAME_NOT_EXIST(400,"用户名不存在或者密码错误"),
    CAPTURE_ERROR(2002,"验证码错误"),
    NOT_LOGIN(4003,"未登录"),
    CREATE_CAPTURE_ERROR(1001,"创建验证码失败"),
    CAPTCHA_ERROR(2003,"验证码错误"),


    FILE_UPLOAD_NULL(1002,"文件上传为空"),
    FILE_UPLOAD_NOT_IMAGE(1003,"文件上传不是图片格式"),
    FILE_UPLOAD_ERROR(1004,"文件上传失败"),

    EXPORT_SUCCESS(1005,"导出操作日志成功"),
    EXPORT_ERROR(1006,"导出操作日志失败"),

//    PASSWORD_UPDATE_SUCCESS(1007,"修改密码成功"),
    PASSWORD_NOT_MATCH(4004,"两次输入的密码不一致"),
    DIFF_PASSWORD(4004,"新密码和旧密码不能相同"),
    OLD_PASSWORD_ERROR(4006,"旧密码错误"),
    PASSWORD_UPDATE_SUCCESS(1007,"修改密码成功,但保存日志失败"),
    ADMIN_NOT_EXIST(4005,"管理员不存在"),

    FORCE_LOGOUT_ERROR(4008,"没有提供有效的token，无法执行强制下线操作"),

    CONTACT_INFO_UPDATE_SUCCESS(1008,"更新联系信息成功"),
    NEW_PASSWORD_ERROR(4004,"新密码和旧密码不能相同");



    /**
     * 响应状态码**/
    private final Integer code;


    /**
     * 响应提示信息**/
    private final String message;



}
