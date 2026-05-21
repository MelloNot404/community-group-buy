package com.example.groupbuy.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.groupbuy.common.LayuiPageResult;
import com.example.groupbuy.common.Result;
import com.example.groupbuy.entity.OrderItem;
import com.example.groupbuy.entity.Orders;
import com.example.groupbuy.service.OrderItemService;
import com.example.groupbuy.service.OrdersService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrdersController {
    private final OrdersService ordersService;
    private final OrderItemService orderItemService;

    public OrdersController(OrdersService ordersService, OrderItemService orderItemService) {
        this.ordersService = ordersService;
        this.orderItemService = orderItemService;
    }

    @GetMapping("/list")
    public LayuiPageResult<Orders> list(String orderNo, Integer userId, Integer status,
                                        String receiverName, String receiverPhone,
                                        @RequestParam(defaultValue = "1") Integer page,
                                        @RequestParam(defaultValue = "10") Integer limit) {
        QueryWrapper<Orders> wrapper = new QueryWrapper<>();
        wrapper.like(orderNo != null && !orderNo.isBlank(), "order_no", orderNo);
        wrapper.eq(userId != null, "user_id", userId);
        wrapper.eq(status != null, "status", status);
        wrapper.like(receiverName != null && !receiverName.isBlank(), "receiver_name", receiverName);
        wrapper.like(receiverPhone != null && !receiverPhone.isBlank(), "receiver_phone", receiverPhone);
        wrapper.orderByDesc("create_time");
        Page<Orders> result = ordersService.page(new Page<>(page, limit), wrapper);
        return new LayuiPageResult<>(result.getTotal(), result.getRecords());
    }

    @GetMapping("/get/{id}")
    public Result get(@PathVariable Integer id) {
        return Result.success().data("info", ordersService.getById(id));
    }

    @GetMapping("/items/{orderId}")
    public Result items(@PathVariable Integer orderId) {
        QueryWrapper<OrderItem> wrapper = new QueryWrapper<>();
        wrapper.eq("order_id", orderId);
        return Result.success().data("items", orderItemService.list(wrapper));
    }

    @PostMapping("/update")
    public Result update(Orders orders) {
        ordersService.updateById(orders);
        return Result.success().msg("修改成功");
    }

    @GetMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        ordersService.removeById(id);
        return Result.success().msg("删除成功");
    }

    @DeleteMapping("/batchDelete/{ids}")
    public Result batchDelete(@PathVariable String ids) {
        if (ids == null || ids.isBlank()) {
            return Result.error().msg("删除ID不能为空");
        }
        List<Integer> idList = Arrays.stream(ids.split(","))
                .map(String::trim)
                .filter(id -> !id.isEmpty())
                .map(Integer::parseInt)
                .toList();
        if (idList.isEmpty()) {
            return Result.error().msg("没有有效的订单ID");
        }
        ordersService.removeByIds(idList);
        return Result.success().msg("批量删除成功");
    }
}
