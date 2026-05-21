package com.example.groupbuy.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.groupbuy.entity.Orders;
import com.example.groupbuy.mapper.OrdersMapper;
import com.example.groupbuy.service.OrdersService;
import org.springframework.stereotype.Service;

@Service
public class OrdersServiceImpl extends ServiceImpl<OrdersMapper, Orders> implements OrdersService {
}
