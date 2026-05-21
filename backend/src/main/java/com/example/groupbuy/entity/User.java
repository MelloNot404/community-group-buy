package com.example.groupbuy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String username;
    private String password;
    private String realName;
    private String phone;
    private String address;
    private Integer role;
    private Integer status;
    private Integer couponStatus;
    private LocalDateTime couponReceiveTime;
    private LocalDateTime couponUseTime;
    private LocalDateTime createTime;
}
