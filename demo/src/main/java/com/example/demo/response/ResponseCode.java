package com.example.demo.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum ResponseCode {

    SUCCESS(200,"操作成功"),
    ERROR(500,"操作失败"),
    USERNAME_EXIST(400,"用户名已存在"),
    CREATE_CAPTURE_ERROR(1001,"创建验证码失败");


    /**
     * 响应状态码**/
    private final Integer code;


    /**
     * 响应提示信息**/
    private final String message;



}
