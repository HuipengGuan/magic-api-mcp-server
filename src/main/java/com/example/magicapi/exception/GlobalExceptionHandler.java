package com.example.magicapi.exception;

import com.example.magicapi.base.WrapMapper;
import com.example.magicapi.base.Wrapper;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理
 * 
 * @author Magic API Demo
 * @since 1.0.0
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理参数校验异常
     * 
     * @param e 参数校验异常
     * @return 统一响应结果
     */
    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    public Wrapper handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        String message = "参数有误：" + e.getBindingResult().getFieldError().getDefaultMessage();
        return WrapMapper.wrap(Wrapper.ILLEGAL_ARGUMENT_CODE, message, null);
    }

    /**
     * 处理系统异常
     * 
     * @param e 系统异常
     * @return 统一响应结果
     */
    @ExceptionHandler(value = Exception.class)
    public Wrapper handleException(Exception e) {
        return WrapMapper.wrap(Wrapper.ERROR_CODE, e.getMessage(), null);
    }
}