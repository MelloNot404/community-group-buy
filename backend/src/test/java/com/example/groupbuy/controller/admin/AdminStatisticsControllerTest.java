package com.example.groupbuy.controller.admin;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.example.groupbuy.common.Result;
import com.example.groupbuy.entity.Orders;
import com.example.groupbuy.service.GoodsService;
import com.example.groupbuy.service.GroupBuyService;
import com.example.groupbuy.service.OrdersService;
import com.example.groupbuy.service.UserService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AdminStatisticsControllerTest {

    @Test
    @SuppressWarnings("unchecked")
    void overviewReturnsCountsSalesAndOrderStatusSummary() {
        UserService userService = mock(UserService.class);
        GoodsService goodsService = mock(GoodsService.class);
        GroupBuyService groupBuyService = mock(GroupBuyService.class);
        OrdersService ordersService = mock(OrdersService.class);
        AdminStatisticsController controller = new AdminStatisticsController(
                userService, goodsService, groupBuyService, ordersService);

        when(userService.count()).thenReturn(2L);
        when(goodsService.count()).thenReturn(5L);
        when(goodsService.count(any(Wrapper.class))).thenReturn(1L);
        when(groupBuyService.count(any(Wrapper.class))).thenReturn(3L);
        when(ordersService.count()).thenReturn(3L);
        when(ordersService.list()).thenReturn(List.of(
                order(1, "12.50"),
                order(1, "20.00"),
                order(2, "9.90")
        ));

        Result result = controller.overview();

        Map<String, Object> overview = (Map<String, Object>) result.getData().get("overview");
        Map<String, Long> statusCounts = (Map<String, Long>) overview.get("statusCounts");
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(overview.get("userCount")).isEqualTo(2L);
        assertThat(overview.get("goodsCount")).isEqualTo(5L);
        assertThat(overview.get("activeGroupBuyCount")).isEqualTo(3L);
        assertThat(overview.get("orderCount")).isEqualTo(3L);
        assertThat(overview.get("lowStockGoodsCount")).isEqualTo(1L);
        assertThat(overview.get("totalSales")).isEqualTo(new BigDecimal("42.40"));
        assertThat(statusCounts.get("paid")).isEqualTo(2L);
        assertThat(statusCounts.get("completed")).isEqualTo(1L);
    }

    private Orders order(Integer status, String totalPrice) {
        Orders order = new Orders();
        order.setStatus(status);
        order.setTotalPrice(new BigDecimal(totalPrice));
        return order;
    }
}
