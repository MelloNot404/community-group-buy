package com.example.groupbuy.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.groupbuy.common.LayuiPageResult;
import com.example.groupbuy.common.Result;
import com.example.groupbuy.entity.User;
import com.example.groupbuy.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/list")
    public LayuiPageResult<User> list(String username, String realName, String phone, Integer role,
                                      @RequestParam(defaultValue = "1") Integer page,
                                      @RequestParam(defaultValue = "10") Integer limit) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.like(username != null && !username.isBlank(), "username", username);
        wrapper.like(realName != null && !realName.isBlank(), "real_name", realName);
        wrapper.like(phone != null && !phone.isBlank(), "phone", phone);
        wrapper.eq(role != null, "role", role);
        wrapper.orderByDesc("id");
        Page<User> result = userService.page(new Page<>(page, limit), wrapper);
        return new LayuiPageResult<>(result.getTotal(), result.getRecords());
    }

    @PostMapping("/add")
    public Result add(User user) {
        userService.save(user);
        return Result.success().msg("添加成功");
    }

    @GetMapping("/get/{id}")
    public Result get(@PathVariable Integer id) {
        return Result.success().data("info", userService.getById(id));
    }

    @PostMapping("/update")
    public Result update(User user) {
        userService.updateById(user);
        return Result.success().msg("修改成功");
    }

    @GetMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        userService.removeById(id);
        return Result.success().msg("删除成功");
    }

    @DeleteMapping("/batchDelete/{ids}")
    public Result batchDelete(@PathVariable String ids) {
        List<Integer> idList = parseIds(ids);
        if (idList.isEmpty()) {
            return Result.error().msg("删除ID不能为空");
        }
        userService.removeByIds(idList);
        return Result.success().msg("批量删除成功");
    }

    private List<Integer> parseIds(String ids) {
        if (ids == null || ids.isBlank()) {
            return List.of();
        }
        return Arrays.stream(ids.split(","))
                .map(String::trim)
                .filter(id -> !id.isEmpty())
                .map(Integer::parseInt)
                .toList();
    }
}
