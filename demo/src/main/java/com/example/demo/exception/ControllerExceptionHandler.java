package com.example.demo.exception;

import cn.dev33.satoken.exception.NotLoginException;
import com.example.demo.response.R;
import com.example.demo.response.ResponseCode;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice//全局异常处理(只要在Controller层抛出异常，就会被捕获)
public class ControllerExceptionHandler {

    @ExceptionHandler(Exception.class)
    public R<Void> handleExcception(Exception e){
        return R.fail(e.getMessage());
    }

    @ExceptionHandler(BussinessException.class)
    public R<Void> handleBussinessException(BussinessException e){
        return R.fail(e.getCode(),e.getMessage());
    }

    @ExceptionHandler(NotLoginException.class)
    public R<Void> handleNotLoginException(NotLoginException e){
        return R.fail(ResponseCode.NOT_LOGIN.getMessage());
    }


}
