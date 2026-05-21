package com.example.groupbuy.common;

import java.util.List;

public class LayuiPageResult<T> {
    private Integer code = 0;
    private String msg = "";
    private Long count;
    private List<T> data;

    public LayuiPageResult(Long count, List<T> data) {
        this.count = count;
        this.data = data;
    }

    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

    public Long getCount() {
        return count;
    }

    public List<T> getData() {
        return data;
    }
}
