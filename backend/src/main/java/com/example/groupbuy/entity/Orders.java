package com.example.groupbuy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("orders")
public class Orders {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String orderNo;
    private Integer userId;
    private BigDecimal totalPrice;
    private Integer status;
    private String receiverName;
    private String receiverPhone;
    private String address;
    private String couponName;
    private BigDecimal couponDiscount;
    private BigDecimal payAmount;
    private LocalDateTime createTime;
}
