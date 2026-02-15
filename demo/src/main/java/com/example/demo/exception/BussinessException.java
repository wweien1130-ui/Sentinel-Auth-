package com.example.demo.exception;

import com.example.demo.response.ResponseCode;
import lombok.Data;

@Data
public class BussinessException extends RuntimeException{
    /**
     * 业务异常
     * @param message 异常信息
     */
    private String message;
    /**
     * 异常码
     */
    private Integer code;

    public BussinessException(String message) {
        this.message = message;
    }

    public BussinessException(String message, Integer code) {
        this.message = message;
        this.code = code;
    }

    public BussinessException(ResponseCode responseCode) {
        this.message = responseCode.getMessage();
        this.code = responseCode.getCode();
    }
}
