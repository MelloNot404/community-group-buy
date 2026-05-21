package com.example.groupbuy.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.groupbuy.entity.GroupBuy;
import com.example.groupbuy.mapper.GroupBuyMapper;
import com.example.groupbuy.service.GroupBuyService;
import org.springframework.stereotype.Service;

@Service
public class GroupBuyServiceImpl extends ServiceImpl<GroupBuyMapper, GroupBuy> implements GroupBuyService {
}
