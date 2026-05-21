package com.example.groupbuy.controller.admin;

import com.example.groupbuy.common.Result;
import com.example.groupbuy.entity.User;
import com.example.groupbuy.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminLoginController {
    private final UserService userService;

    public AdminLoginController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    public Result login(@RequestBody Map<String, String> loginData, HttpServletRequest request) {
        String username = trimToEmpty(loginData.get("username"));
        String password = trimToEmpty(loginData.get("password"));

        if (username.isEmpty()) {
            return Result.error().msg("用户名不能为空");
        }
        if (password.isEmpty()) {
            return Result.error().msg("密码不能为空");
        }

        User user = userService.findByUsernameAndPassword(username, password);
        if (user == null) {
            return Result.error().msg("用户名或密码错误");
        }
        if (!Integer.valueOf(1).equals(user.getRole())) {
            return Result.error().msg("当前账号不是管理员");
        }
        if (Integer.valueOf(0).equals(user.getStatus())) {
            return Result.error().msg("账号已被禁用");
        }

        request.getSession().setAttribute("loginUser", user);
        return Result.success().msg("登录成功");
    }

    @GetMapping("/logout")
    public Result logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return Result.success().msg("退出成功");
    }

    @GetMapping("/current-user")
    public Result currentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loginUser") == null) {
            return Result.error().msg("未登录");
        }
        return Result.success().data("user", session.getAttribute("loginUser"));
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
