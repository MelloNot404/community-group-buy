package com.example.groupbuy.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.groupbuy.common.Result;
import com.example.groupbuy.entity.Goods;
import com.example.groupbuy.entity.GroupBuy;
import com.example.groupbuy.entity.Orders;
import com.example.groupbuy.service.GoodsService;
import com.example.groupbuy.service.GroupBuyService;
import com.example.groupbuy.service.OrdersService;
import com.example.groupbuy.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/statistics")
public class AdminStatisticsController {
    private static final int LOW_STOCK_LIMIT = 20;

    private final UserService userService;
    private final GoodsService goodsService;
    private final GroupBuyService groupBuyService;
    private final OrdersService ordersService;

    public AdminStatisticsController(UserService userService,
                                     GoodsService goodsService,
                                     GroupBuyService groupBuyService,
                                     OrdersService ordersService) {
        this.userService = userService;
        this.goodsService = goodsService;
        this.groupBuyService = groupBuyService;
        this.ordersService = ordersService;
    }

    @GetMapping("/overview")
    public Result overview() {
        List<Orders> orders = ordersService.list();
        Map<String, Long> statusCounts = buildStatusCounts(orders);
        BigDecimal totalSales = orders.stream()
                .map(order -> order.getTotalPrice() == null ? BigDecimal.ZERO : order.getTotalPrice())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        QueryWrapper<GroupBuy> activeGroupWrapper = new QueryWrapper<>();
        activeGroupWrapper.eq("status", 1);
        QueryWrapper<Goods> lowStockWrapper = new QueryWrapper<>();
        lowStockWrapper.le("stock", LOW_STOCK_LIMIT);

        Map<String, Object> overview = new LinkedHashMap<>();
        overview.put("userCount", userService.count());
        overview.put("goodsCount", goodsService.count());
        overview.put("activeGroupBuyCount", groupBuyService.count(activeGroupWrapper));
        overview.put("orderCount", ordersService.count());
        overview.put("lowStockGoodsCount", goodsService.count(lowStockWrapper));
        overview.put("totalSales", totalSales);
        overview.put("statusCounts", statusCounts);

        return Result.success().data("overview", overview);
    }

    private Map<String, Long> buildStatusCounts(List<Orders> orders) {
        Map<String, Long> counts = new LinkedHashMap<>();
        counts.put("unpaid", countStatus(orders, 0));
        counts.put("paid", countStatus(orders, 1));
        counts.put("completed", countStatus(orders, 2));
        counts.put("canceled", countStatus(orders, 3));
        return counts;
    }

    private long countStatus(List<Orders> orders, Integer status) {
        return orders.stream()
                .filter(order -> status.equals(order.getStatus()))
                .count();
    }
}
