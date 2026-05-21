package com.example.groupbuy.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.groupbuy.entity.CommunityInfo;
import com.example.groupbuy.mapper.CommunityInfoMapper;
import com.example.groupbuy.service.CommunityInfoService;
import org.springframework.stereotype.Service;

@Service
public class CommunityInfoServiceImpl extends ServiceImpl<CommunityInfoMapper, CommunityInfo> implements CommunityInfoService {
}
