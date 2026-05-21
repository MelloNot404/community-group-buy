package com.example.groupbuy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("goods")
public class Goods {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer typeId;
    private String name;
    private BigDecimal price;
    private Integer stock;
    private String imgUrl;
    private String description;
    private Integer status;
    private LocalDateTime createTime;
}
