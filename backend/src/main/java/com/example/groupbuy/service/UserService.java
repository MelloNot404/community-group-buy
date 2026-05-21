package com.example.groupbuy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.groupbuy.entity.User;

public interface UserService extends IService<User> {
    User findByUsername(String username);

    User findByUsernameAndPassword(String username, String password);
}
