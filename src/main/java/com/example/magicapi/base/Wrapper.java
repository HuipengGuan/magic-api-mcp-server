package com.example.magicapi.base;

import java.io.Serializable;

/**
 * 统一响应包装类
 * 
 * @author Magic API Demo
 * @since 1.0.0
 */
public class Wrapper<T> implements Serializable {

    /**
     * 成功码
     */
    public static final int SUCCESS_CODE = 200;

    /**
     * 成功信息
     */
    public static final String SUCCESS_MESSAGE = "操作成功";

    /**
     * 错误码
     */
    public static final int ERROR_CODE = 500;

    /**
     * 错误信息
     */
    public static final String ERROR_MESSAGE = "系统异常，请稍后重试！";

    /**
     * 错误码：参数非法
     */
    public static final int ILLEGAL_ARGUMENT_CODE = 400;

    /**
     * 错误信息：参数非法
     */
    public static final String ILLEGAL_ARGUMENT_MESSAGE = "请求参数非法，请核查！";

    /**
     * 错误码：未授权
     */
    public static final int AUTHORIZATION_CODE = 401;

    /**
     * 错误信息：未授权
     */
    public static final String AUTHORIZATION_MESSAGE = "Token has expired";

    /**
     * 编号
     */
    private int code;

    /**
     * 信息
     */
    private String message;

    /**
     * 结果数据
     */
    private T result;

    public Wrapper() {
        this(SUCCESS_CODE, SUCCESS_MESSAGE);
    }

    public Wrapper(int code, String message) {
        this.code(code).message(message);
    }

    public Wrapper(int code, String message, T result) {
        super();
        this.code(code).message(message).result(result);
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getResult() {
        return result;
    }

    public void setResult(T result) {
        this.result = result;
    }

    public Wrapper<T> code(int code) {
        this.setCode(code);
        return this;
    }

    public Wrapper<T> message(String message) {
        this.setMessage(message);
        return this;
    }

    public Wrapper<T> result(T result) {
        this.setResult(result);
        return this;
    }

    @Override
    public String toString() {
        return "Wrapper{" +
                "code=" + code +
                ", message='" + message + '\'' +
                ", result=" + result +
                '}';
    }

    public boolean isSuccess() {
        return this.getCode() == Wrapper.SUCCESS_CODE;
    }

    public boolean isFail() {
        return !isSuccess();
    }
}