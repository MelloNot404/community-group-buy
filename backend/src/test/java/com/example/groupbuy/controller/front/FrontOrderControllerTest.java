package com.example.groupbuy.controller.front;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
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
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockHttpServletRequest;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FrontOrderControllerTest {

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void submitCreatesOrderAndOrderItem() {
        GroupBuyService groupBuyService = mock(GroupBuyService.class);
        GoodsService goodsService = mock(GoodsService.class);
        OrdersService ordersService = mock(OrdersService.class);
        OrderItemService orderItemService = mock(OrderItemService.class);
        UserService userService = mock(UserService.class);
        FrontOrderController controller = new FrontOrderController(groupBuyService, goodsService, ordersService, orderItemService, userService);

        GroupBuy groupBuy = activeGroupBuy();
        Goods goods = goods();
        when(groupBuyService.getById(3)).thenReturn(groupBuy);
        when(goodsService.getById(8)).thenReturn(goods);
        when(ordersService.save(any(Orders.class))).thenAnswer(invocation -> {
            Orders order = invocation.getArgument(0);
            order.setId(99);
            return true;
        });

        Result result = controller.submit((Map) orderData("2"), new MockHttpServletRequest());

        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).containsKeys("orderNo", "totalPrice");
        assertThat(result.getData().get("totalPrice")).isEqualTo(new BigDecimal("25.00"));
        verify(ordersService).save(any(Orders.class));
        verify(orderItemService).save(any());
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void submitUsesLoggedInFrontUserId() {
        GroupBuyService groupBuyService = mock(GroupBuyService.class);
        GoodsService goodsService = mock(GoodsService.class);
        OrdersService ordersService = mock(OrdersService.class);
        OrderItemService orderItemService = mock(OrderItemService.class);
        UserService userService = mock(UserService.class);
        FrontOrderController controller = new FrontOrderController(groupBuyService, goodsService, ordersService, orderItemService, userService);

        when(groupBuyService.getById(3)).thenReturn(activeGroupBuy());
        when(goodsService.getById(8)).thenReturn(goods());
        when(ordersService.save(any(Orders.class))).thenAnswer(invocation -> {
            Orders order = invocation.getArgument(0);
            order.setId(99);
            return true;
        });

        User user = new User();
        user.setId(7);
        user.setUsername("buyer");
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.getSession().setAttribute("frontUser", user);

        Result result = controller.submit((Map) orderData("1"), request);

        ArgumentCaptor<Orders> captor = ArgumentCaptor.forClass(Orders.class);
        verify(ordersService).save(captor.capture());
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(captor.getValue().getUserId()).isEqualTo(7);
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void submitCreatesOneOrderWithMultipleItemsAndUpdatesStock() {
        GroupBuyService groupBuyService = mock(GroupBuyService.class);
        GoodsService goodsService = mock(GoodsService.class);
        OrdersService ordersService = mock(OrdersService.class);
        OrderItemService orderItemService = mock(OrderItemService.class);
        UserService userService = mock(UserService.class);
        FrontOrderController controller = new FrontOrderController(groupBuyService, goodsService, ordersService, orderItemService, userService);

        GroupBuy appleGroup = groupBuy(3, 8, "12.50");
        GroupBuy eggGroup = groupBuy(4, 9, "20.00");
        Goods apple = goods(8, "Test Apple", 10);
        Goods eggs = goods(9, "Test Eggs", 5);
        when(groupBuyService.getById(3)).thenReturn(appleGroup);
        when(groupBuyService.getById(4)).thenReturn(eggGroup);
        when(goodsService.getById(8)).thenReturn(apple);
        when(goodsService.getById(9)).thenReturn(eggs);
        when(ordersService.save(any(Orders.class))).thenAnswer(invocation -> {
            Orders order = invocation.getArgument(0);
            order.setId(100);
            return true;
        });

        Result result = controller.submit((Map) multiItemOrderData(), new MockHttpServletRequest());

        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData().get("totalPrice")).isEqualTo(new BigDecimal("65.00"));
        ArgumentCaptor<OrderItem> itemCaptor = ArgumentCaptor.forClass(OrderItem.class);
        verify(orderItemService, times(2)).save(itemCaptor.capture());
        assertThat(itemCaptor.getAllValues())
                .extracting(OrderItem::getGoodsName, OrderItem::getQuantity, OrderItem::getTotalPrice)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("Test Apple", 2, new BigDecimal("25.00")),
                        org.assertj.core.groups.Tuple.tuple("Test Eggs", 2, new BigDecimal("40.00"))
                );
        assertThat(apple.getStock()).isEqualTo(8);
        assertThat(eggs.getStock()).isEqualTo(3);
        verify(goodsService, times(2)).updateById(any(Goods.class));
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void submitRejectsOrderWhenStockIsInsufficient() {
        GroupBuyService groupBuyService = mock(GroupBuyService.class);
        GoodsService goodsService = mock(GoodsService.class);
        OrdersService ordersService = mock(OrdersService.class);
        OrderItemService orderItemService = mock(OrderItemService.class);
        UserService userService = mock(UserService.class);
        FrontOrderController controller = new FrontOrderController(groupBuyService, goodsService, ordersService, orderItemService, userService);

        when(groupBuyService.getById(3)).thenReturn(activeGroupBuy());
        when(goodsService.getById(8)).thenReturn(goods(8, "Test Goods", 1));

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("items", List.of(Map.of("groupBuyId", 3, "quantity", 2)));
        data.put("receiverName", "Test User");
        data.put("receiverPhone", "13800000000");
        data.put("address", "Community pickup point");

        Result result = controller.submit((Map) data, new MockHttpServletRequest());

        assertThat(result.getCode()).isEqualTo(500);
        assertThat(result.getMsg()).contains("库存");
        verify(ordersService, never()).save(any(Orders.class));
        verify(orderItemService, never()).save(any(OrderItem.class));
        verify(goodsService, never()).updateById(any(Goods.class));
    }

    @Test
    @SuppressWarnings("unchecked")
    void listReturnsLoggedInUsersOrdersWithItems() {
        GroupBuyService groupBuyService = mock(GroupBuyService.class);
        GoodsService goodsService = mock(GoodsService.class);
        OrdersService ordersService = mock(OrdersService.class);
        OrderItemService orderItemService = mock(OrderItemService.class);
        UserService userService = mock(UserService.class);
        FrontOrderController controller = new FrontOrderController(groupBuyService, goodsService, ordersService, orderItemService, userService);

        Orders order = new Orders();
        order.setId(12);
        order.setOrderNo("CGB20260520001");
        order.setUserId(7);
        order.setTotalPrice(new BigDecimal("25.00"));
        order.setStatus(1);
        order.setReceiverName("Test User");
        order.setReceiverPhone("13800000000");
        order.setAddress("Community pickup point");

        OrderItem item = new OrderItem();
        item.setOrderId(12);
        item.setGoodsName("Test Goods");
        item.setPrice(new BigDecimal("12.50"));
        item.setQuantity(2);
        item.setTotalPrice(new BigDecimal("25.00"));

        when(ordersService.list(any(Wrapper.class))).thenReturn(List.of(order));
        when(orderItemService.list(any(Wrapper.class))).thenReturn(List.of(item));

        User user = new User();
        user.setId(7);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.getSession().setAttribute("frontUser", user);

        Result result = controller.list(request, null);

        List<Map<String, Object>> orders = (List<Map<String, Object>>) result.getData().get("orders");
        List<OrderItem> items = (List<OrderItem>) orders.get(0).get("items");
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(orders).hasSize(1);
        assertThat(orders.get(0).get("orderNo")).isEqualTo("CGB20260520001");
        assertThat(items).hasSize(1);
        assertThat(items.get(0).getGoodsName()).isEqualTo("Test Goods");
    }

    @Test
    void cancelPaidOrderMarksOrderCanceledAndRestoresStock() {
        GroupBuyService groupBuyService = mock(GroupBuyService.class);
        GoodsService goodsService = mock(GoodsService.class);
        OrdersService ordersService = mock(OrdersService.class);
        OrderItemService orderItemService = mock(OrderItemService.class);
        UserService userService = mock(UserService.class);
        FrontOrderController controller = new FrontOrderController(groupBuyService, goodsService, ordersService, orderItemService, userService);

        Orders order = new Orders();
        order.setId(12);
        order.setUserId(7);
        order.setStatus(1);

        OrderItem item = new OrderItem();
        item.setOrderId(12);
        item.setGoodsId(8);
        item.setQuantity(2);

        Goods goods = goods(8, "Test Goods", 5);

        when(ordersService.getById(12)).thenReturn(order);
        when(orderItemService.list(any(Wrapper.class))).thenReturn(List.of(item));
        when(goodsService.getById(8)).thenReturn(goods);

        Result result = controller.cancel(12, loggedInRequest(7));

        assertThat(result.getCode()).isEqualTo(200);
        assertThat(order.getStatus()).isEqualTo(3);
        assertThat(goods.getStock()).isEqualTo(7);
        verify(ordersService).updateById(order);
        verify(goodsService).updateById(goods);
    }

    @Test
    void cancelRejectsOrdersBelongingToAnotherUser() {
        GroupBuyService groupBuyService = mock(GroupBuyService.class);
        GoodsService goodsService = mock(GoodsService.class);
        OrdersService ordersService = mock(OrdersService.class);
        OrderItemService orderItemService = mock(OrderItemService.class);
        UserService userService = mock(UserService.class);
        FrontOrderController controller = new FrontOrderController(groupBuyService, goodsService, ordersService, orderItemService, userService);

        Orders order = new Orders();
        order.setId(12);
        order.setUserId(8);
        order.setStatus(1);
        when(ordersService.getById(12)).thenReturn(order);

        Result result = controller.cancel(12, loggedInRequest(7));

        assertThat(result.getCode()).isEqualTo(500);
        assertThat(result.getMsg()).contains("只能取消自己的订单");
        verify(ordersService, never()).updateById(any(Orders.class));
        verify(goodsService, never()).updateById(any(Goods.class));
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void submitAppliesCouponWhenThresholdIsMet() {
        GroupBuyService groupBuyService = mock(GroupBuyService.class);
        GoodsService goodsService = mock(GoodsService.class);
        OrdersService ordersService = mock(OrdersService.class);
        OrderItemService orderItemService = mock(OrderItemService.class);
        UserService userService = mock(UserService.class);
        FrontOrderController controller = new FrontOrderController(groupBuyService, goodsService, ordersService, orderItemService, userService);

        when(groupBuyService.getById(3)).thenReturn(groupBuy(3, 8, "55.00"));
        when(goodsService.getById(8)).thenReturn(goods(8, "Test Goods", 20));
        when(ordersService.save(any(Orders.class))).thenAnswer(invocation -> {
            Orders order = invocation.getArgument(0);
            order.setId(99);
            return true;
        });
        when(userService.updateById(any(User.class))).thenReturn(true);

        MockHttpServletRequest request = loggedInRequest(7);
        User user = (User) request.getSession().getAttribute("frontUser");
        user.setCouponStatus(1);

        Map<String, Object> data = new LinkedHashMap<>(orderData("2"));
        data.put("couponSelected", true);

        Result result = controller.submit((Map) data, request);

        ArgumentCaptor<Orders> orderCaptor = ArgumentCaptor.forClass(Orders.class);
        verify(ordersService).save(orderCaptor.capture());
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData().get("totalPrice")).isEqualTo(new BigDecimal("110.00"));
        assertThat(result.getData().get("payAmount")).isEqualTo(new BigDecimal("90.00"));
        assertThat(orderCaptor.getValue().getCouponDiscount()).isEqualTo(new BigDecimal("20.00"));
        assertThat(orderCaptor.getValue().getPayAmount()).isEqualTo(new BigDecimal("90.00"));
        assertThat(((User) request.getSession().getAttribute("frontUser")).getCouponStatus()).isEqualTo(2);
        verify(userService).updateById(any(User.class));
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void submitRejectsCouponWhenThresholdIsNotMet() {
        GroupBuyService groupBuyService = mock(GroupBuyService.class);
        GoodsService goodsService = mock(GoodsService.class);
        OrdersService ordersService = mock(OrdersService.class);
        OrderItemService orderItemService = mock(OrderItemService.class);
        UserService userService = mock(UserService.class);
        FrontOrderController controller = new FrontOrderController(groupBuyService, goodsService, ordersService, orderItemService, userService);

        when(groupBuyService.getById(3)).thenReturn(activeGroupBuy());
        when(goodsService.getById(8)).thenReturn(goods());

        MockHttpServletRequest request = loggedInRequest(7);
        User user = (User) request.getSession().getAttribute("frontUser");
        user.setCouponStatus(1);

        Map<String, Object> data = new LinkedHashMap<>(orderData("1"));
        data.put("couponSelected", true);

        Result result = controller.submit((Map) data, request);

        assertThat(result.getCode()).isEqualTo(500);
        assertThat(result.getMsg()).contains("满100");
        verify(ordersService, never()).save(any(Orders.class));
        verify(userService, never()).updateById(any(User.class));
    }

    private GroupBuy activeGroupBuy() {
        return groupBuy(3, 8, "12.50");
    }

    private Goods goods() {
        return goods(8, "Test Goods", 20);
    }

    private GroupBuy groupBuy(Integer id, Integer goodsId, String groupPrice) {
        GroupBuy groupBuy = new GroupBuy();
        groupBuy.setId(id);
        groupBuy.setGoodsId(goodsId);
        groupBuy.setGroupPrice(new BigDecimal(groupPrice));
        groupBuy.setStatus(1);
        return groupBuy;
    }

    private Goods goods(Integer id, String name, Integer stock) {
        Goods goods = new Goods();
        goods.setId(id);
        goods.setName(name);
        goods.setStock(stock);
        return goods;
    }

    private Map<String, Object> orderData(String quantity) {
        return Map.of(
                "groupBuyId", "3",
                "quantity", quantity,
                "receiverName", "Test User",
                "receiverPhone", "13800000000",
                "address", "Community pickup point"
        );
    }

    private Map<String, Object> multiItemOrderData() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("items", List.of(
                Map.of("groupBuyId", 3, "quantity", 2),
                Map.of("groupBuyId", 4, "quantity", 2)
        ));
        data.put("receiverName", "Test User");
        data.put("receiverPhone", "13800000000");
        data.put("address", "Community pickup point");
        return data;
    }

    private MockHttpServletRequest loggedInRequest(Integer userId) {
        User user = new User();
        user.setId(userId);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.getSession().setAttribute("frontUser", user);
        return request;
    }
}
