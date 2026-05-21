package com.example.groupbuy.controller.front;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.groupbuy.common.Result;
import com.example.groupbuy.entity.Goods;
import com.example.groupbuy.entity.GroupBuy;
import com.example.groupbuy.entity.OrderItem;
import com.example.groupbuy.entity.Orders;
import com.example.groupbuy.entity.User;
import com.example.groupbuy.service.GoodsService;
import com.example.groupbuy.service.GroupBuyService;
import com.example.groupbuy.service.OrderItemService;
import com.example.groupbuy.service.OrdersService;
import com.example.groupbuy.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/front/orders")
public class FrontOrderController {
    private static final Integer DEFAULT_USER_ID = 2;
    private static final int COUPON_STATUS_UNUSED = 1;
    private static final int COUPON_STATUS_USED = 2;
    private static final BigDecimal COUPON_THRESHOLD = new BigDecimal("100.00");
    private static final BigDecimal COUPON_DISCOUNT = new BigDecimal("20.00");
    private static final String COUPON_NAME = "满100减20";

    private final GroupBuyService groupBuyService;
    private final GoodsService goodsService;
    private final OrdersService ordersService;
    private final OrderItemService orderItemService;
    private final UserService userService;

    public FrontOrderController(GroupBuyService groupBuyService,
                                GoodsService goodsService,
                                OrdersService ordersService,
                                OrderItemService orderItemService,
                                UserService userService) {
        this.groupBuyService = groupBuyService;
        this.goodsService = goodsService;
        this.ordersService = ordersService;
        this.orderItemService = orderItemService;
        this.userService = userService;
    }

    @PostMapping("/submit")
    @Transactional
    public Result submit(@RequestBody Map<String, Object> data, HttpServletRequest request) {
        List<SubmitItem> submitItems = parseSubmitItems(data);
        if (submitItems.isEmpty()) {
            return Result.error().msg("订单参数不正确");
        }

        List<OrderItemPlan> itemPlans = new ArrayList<>();
        BigDecimal totalPrice = BigDecimal.ZERO;
        for (SubmitItem submitItem : submitItems) {
            GroupBuy groupBuy = groupBuyService.getById(submitItem.groupBuyId());
            if (groupBuy == null || !Integer.valueOf(1).equals(groupBuy.getStatus())) {
                return Result.error().msg("团购不存在或已下架");
            }

            Goods goods = goodsService.getById(groupBuy.getGoodsId());
            if (goods == null) {
                return Result.error().msg("商品不存在");
            }

            int stock = goods.getStock() == null ? 0 : goods.getStock();
            if (stock < submitItem.quantity()) {
                return Result.error().msg(goods.getName() + "库存不足");
            }

            BigDecimal itemTotal = groupBuy.getGroupPrice().multiply(BigDecimal.valueOf(submitItem.quantity()));
            totalPrice = totalPrice.add(itemTotal);
            itemPlans.add(new OrderItemPlan(groupBuy, goods, submitItem.quantity(), itemTotal));
        }

        boolean couponSelected = parseBoolean(data.get("couponSelected"));
        User couponUser = null;
        BigDecimal couponDiscount = BigDecimal.ZERO;
        if (couponSelected) {
            couponUser = getCurrentFrontUser(request);
            if (couponUser == null || couponUser.getId() == null) {
                return Result.error().msg("请先登录后再使用优惠券");
            }
            int couponStatus = couponUser.getCouponStatus() == null ? 0 : couponUser.getCouponStatus();
            if (couponStatus != COUPON_STATUS_UNUSED) {
                return Result.error().msg("优惠券不可用");
            }
            if (totalPrice.compareTo(COUPON_THRESHOLD) < 0) {
                return Result.error().msg("订单满100元才可使用优惠券");
            }
            couponDiscount = COUPON_DISCOUNT;
        }

        BigDecimal payAmount = totalPrice.subtract(couponDiscount);
        String orderNo = buildOrderNo();

        Orders order = new Orders();
        order.setOrderNo(orderNo);
        order.setUserId(resolveUserId(data, request));
        order.setTotalPrice(totalPrice);
        order.setStatus(1);
        order.setReceiverName(trimToEmpty(data.get("receiverName")));
        order.setReceiverPhone(trimToEmpty(data.get("receiverPhone")));
        order.setAddress(trimToEmpty(data.get("address")));
        order.setCouponName(couponDiscount.compareTo(BigDecimal.ZERO) > 0 ? COUPON_NAME : "");
        order.setCouponDiscount(couponDiscount);
        order.setPayAmount(payAmount);
        ordersService.save(order);

        for (OrderItemPlan itemPlan : itemPlans) {
            OrderItem item = new OrderItem();
            item.setOrderId(order.getId());
            item.setGoodsId(itemPlan.goods().getId());
            item.setGoodsName(itemPlan.goods().getName());
            item.setPrice(itemPlan.groupBuy().getGroupPrice());
            item.setQuantity(itemPlan.quantity());
            item.setTotalPrice(itemPlan.totalPrice());
            orderItemService.save(item);

            Goods goods = itemPlan.goods();
            int stock = goods.getStock() == null ? 0 : goods.getStock();
            goods.setStock(stock - itemPlan.quantity());
            goodsService.updateById(goods);
        }

        if (couponUser != null) {
            LocalDateTime now = LocalDateTime.now();
            User updateUser = new User();
            updateUser.setId(couponUser.getId());
            updateUser.setCouponStatus(COUPON_STATUS_USED);
            updateUser.setCouponUseTime(now);
            userService.updateById(updateUser);
            couponUser.setCouponStatus(COUPON_STATUS_USED);
            couponUser.setCouponUseTime(now);
            request.getSession().setAttribute(FrontUserController.FRONT_USER_SESSION_KEY, couponUser);
        }

        return Result.success()
                .msg("提交订单成功")
                .data("orderNo", orderNo)
                .data("totalPrice", totalPrice)
                .data("couponDiscount", couponDiscount)
                .data("payAmount", payAmount);
    }

    @GetMapping("/list")
    public Result list(HttpServletRequest request, @RequestParam(required = false) Integer userId) {
        Integer currentUserId = resolveListUserId(request, userId);
        QueryWrapper<Orders> orderWrapper = new QueryWrapper<>();
        orderWrapper.eq("user_id", currentUserId);
        orderWrapper.orderByDesc("create_time");

        List<Map<String, Object>> orders = ordersService.list(orderWrapper)
                .stream()
                .map(order -> {
                    QueryWrapper<OrderItem> itemWrapper = new QueryWrapper<>();
                    itemWrapper.eq("order_id", order.getId());
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", order.getId());
                    row.put("orderNo", order.getOrderNo());
                    row.put("userId", order.getUserId());
                    row.put("totalPrice", order.getTotalPrice());
                    row.put("couponName", order.getCouponName());
                    row.put("couponDiscount", order.getCouponDiscount() == null ? BigDecimal.ZERO : order.getCouponDiscount());
                    row.put("payAmount", order.getPayAmount() == null ? order.getTotalPrice() : order.getPayAmount());
                    row.put("status", order.getStatus());
                    row.put("receiverName", order.getReceiverName());
                    row.put("receiverPhone", order.getReceiverPhone());
                    row.put("address", order.getAddress());
                    row.put("createTime", order.getCreateTime());
                    row.put("items", orderItemService.list(itemWrapper));
                    return row;
                })
                .toList();

        return Result.success().data("orders", orders);
    }

    @PostMapping("/cancel/{id}")
    @Transactional
    public Result cancel(@PathVariable Integer id, HttpServletRequest request) {
        User frontUser = getFrontUser(request);
        if (frontUser == null || frontUser.getId() == null) {
            return Result.error().msg("请先登录后再取消订单");
        }

        Orders order = ordersService.getById(id);
        if (order == null) {
            return Result.error().msg("订单不存在");
        }
        if (!frontUser.getId().equals(order.getUserId())) {
            return Result.error().msg("只能取消自己的订单");
        }
        if (Integer.valueOf(3).equals(order.getStatus())) {
            return Result.error().msg("订单已取消");
        }
        if (!Integer.valueOf(1).equals(order.getStatus())) {
            return Result.error().msg("只有已支付订单可以取消");
        }

        QueryWrapper<OrderItem> itemWrapper = new QueryWrapper<>();
        itemWrapper.eq("order_id", order.getId());
        List<OrderItem> items = orderItemService.list(itemWrapper);
        for (OrderItem item : items) {
            Goods goods = goodsService.getById(item.getGoodsId());
            if (goods == null) {
                continue;
            }
            int stock = goods.getStock() == null ? 0 : goods.getStock();
            int quantity = item.getQuantity() == null ? 0 : item.getQuantity();
            goods.setStock(stock + quantity);
            goodsService.updateById(goods);
        }

        order.setStatus(3);
        ordersService.updateById(order);
        return Result.success().msg("取消订单成功");
    }

    private String buildOrderNo() {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        return "CGB" + time;
    }

    private Integer resolveUserId(Map<String, Object> data, HttpServletRequest request) {
        User frontUser = getFrontUser(request);
        if (frontUser != null && frontUser.getId() != null) {
            return frontUser.getId();
        }
        Integer userId = parseInteger(data.get("userId"));
        return userId == null ? DEFAULT_USER_ID : userId;
    }

    private Integer resolveListUserId(HttpServletRequest request, Integer userId) {
        User frontUser = getFrontUser(request);
        if (frontUser != null && frontUser.getId() != null) {
            return frontUser.getId();
        }
        return userId == null ? DEFAULT_USER_ID : userId;
    }

    private User getFrontUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object user = session.getAttribute(FrontUserController.FRONT_USER_SESSION_KEY);
        return user instanceof User frontUser ? frontUser : null;
    }

    private User getCurrentFrontUser(HttpServletRequest request) {
        User frontUser = getFrontUser(request);
        if (frontUser == null || frontUser.getId() == null) {
            return frontUser;
        }
        User latestUser = userService.getById(frontUser.getId());
        if (latestUser != null) {
            request.getSession().setAttribute(FrontUserController.FRONT_USER_SESSION_KEY, latestUser);
            return latestUser;
        }
        return frontUser;
    }

    private List<SubmitItem> parseSubmitItems(Map<String, Object> data) {
        List<SubmitItem> submitItems = new ArrayList<>();
        Object rawItems = data.get("items");
        if (rawItems instanceof List<?> items) {
            for (Object rawItem : items) {
                if (!(rawItem instanceof Map<?, ?> itemMap)) {
                    return List.of();
                }
                Integer groupBuyId = parseInteger(itemMap.get("groupBuyId"));
                Integer quantity = parseInteger(itemMap.get("quantity"));
                if (groupBuyId == null || quantity == null || quantity < 1) {
                    return List.of();
                }
                submitItems.add(new SubmitItem(groupBuyId, quantity));
            }
            return submitItems;
        }

        Integer groupBuyId = parseInteger(data.get("groupBuyId"));
        Integer quantity = parseInteger(data.get("quantity"));
        if (groupBuyId == null || quantity == null || quantity < 1) {
            return List.of();
        }
        submitItems.add(new SubmitItem(groupBuyId, quantity));
        return submitItems;
    }

    private Integer parseInteger(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        String text = String.valueOf(value);
        if (text.isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private boolean parseBoolean(Object value) {
        if (value instanceof Boolean booleanValue) {
            return booleanValue;
        }
        if (value == null) {
            return false;
        }
        String text = String.valueOf(value).trim();
        return "true".equalsIgnoreCase(text) || "1".equals(text);
    }

    private String trimToEmpty(Object value) {
        return value == null ? "" : String.valueOf(value).trim();
    }

    private record SubmitItem(Integer groupBuyId, Integer quantity) {
    }

    private record OrderItemPlan(GroupBuy groupBuy, Goods goods, Integer quantity, BigDecimal totalPrice) {
    }
}
