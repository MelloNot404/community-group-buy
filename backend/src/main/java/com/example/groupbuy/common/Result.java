package com.example.groupbuy.common;

import java.util.HashMap;
import java.util.Map;

public class Result {
    private Integer code;
    private String msg;
    private final Map<String, Object> data = new HashMap<>();

    private Result() {
    }

    public static Result success() {
        Result result = new Result();
        result.code = 200;
        result.msg = "操作成功";
        return result;
    }

    public static Result error() {
        Result result = new Result();
        result.code = 500;
        result.msg = "操作失败";
        return result;
    }

    public Result msg(String msg) {
        this.msg = msg;
        return this;
    }

    public Result code(Integer code) {
        this.code = code;
        return this;
    }

    public Result data(String key, Object value) {
        this.data.put(key, value);
        return this;
    }

    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

    public Map<String, Object> getData() {
        return data;
    }
}
