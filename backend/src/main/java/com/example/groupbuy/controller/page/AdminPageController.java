package com.example.groupbuy.controller.page;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminPageController {

    @GetMapping({"/", "/admin/login"})
    public String login() {
        return "admin/login";
    }

    @GetMapping("/admin/index")
    public String index() {
        return "admin/index";
    }

    @GetMapping("/admin/welcome")
    public String welcome() {
        return "admin/welcome";
    }

    @GetMapping("/admin/user")
    public String user() {
        return "admin/user";
    }

    @GetMapping("/admin/goods-type")
    public String goodsType() {
        return "admin/goods-type";
    }

    @GetMapping("/admin/goods")
    public String goods() {
        return "admin/goods";
    }

    @GetMapping("/admin/group-buy")
    public String groupBuy() {
        return "admin/group-buy";
    }

    @GetMapping("/admin/orders")
    public String orders() {
        return "admin/orders";
    }

    @GetMapping("/admin/community-info")
    public String communityInfo() {
        return "admin/community-info";
    }
}
