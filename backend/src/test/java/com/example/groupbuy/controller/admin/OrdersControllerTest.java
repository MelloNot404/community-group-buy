package com.example.groupbuy.controller.admin;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.groupbuy.common.LayuiPageResult;
import com.example.groupbuy.common.Result;
import com.example.groupbuy.entity.OrderItem;
import com.example.groupbuy.entity.Orders;
import com.example.groupbuy.service.OrderItemService;
import com.example.groupbuy.service.OrdersService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OrdersControllerTest {

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void listSupportsReceiverNameAndPhoneFilters() {
        OrdersService ordersService = mock(OrdersService.class);
        OrderItemService orderItemService = mock(OrderItemService.class);
        OrdersController controller = new OrdersController(ordersService, orderItemService);
        when(ordersService.page(any(Page.class), any(Wrapper.class))).thenReturn(new Page<Orders>(1, 10));

        LayuiPageResult<Orders> result = controller.list(null, null, null, "Alice", "139", 1, 10);

        ArgumentCaptor<Wrapper> wrapperCaptor = ArgumentCaptor.forClass(Wrapper.class);
        verify(ordersService).page(any(Page.class), wrapperCaptor.capture());
        String sqlSegment = ((QueryWrapper<?>) wrapperCaptor.getValue()).getCustomSqlSegment();
        assertThat(result.getCode()).isZero();
        assertThat(sqlSegment).contains("receiver_name");
        assertThat(sqlSegment).contains("receiver_phone");
    }

    @Test
    @SuppressWarnings("unchecked")
    void itemsReturnsOrderItemList() {
        OrdersService ordersService = mock(OrdersService.class);
        OrderItemService orderItemService = mock(OrderItemService.class);
        OrdersController controller = new OrdersController(ordersService, orderItemService);

        OrderItem item = new OrderItem();
        item.setOrderId(8);
        item.setGoodsName("Test Goods");
        item.setPrice(new BigDecimal("9.90"));
        item.setQuantity(3);
        item.setTotalPrice(new BigDecimal("29.70"));
        when(orderItemService.list(any(Wrapper.class))).thenReturn(List.of(item));

        Result result = controller.items(8);

        List<OrderItem> items = (List<OrderItem>) result.getData().get("items");
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(items).hasSize(1);
        assertThat(items.get(0).getGoodsName()).isEqualTo("Test Goods");
        assertThat(items.get(0).getTotalPrice()).isEqualTo(new BigDecimal("29.70"));
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void batchDeleteRemovesParsedOrderIds() {
        OrdersService ordersService = mock(OrdersService.class);
        OrderItemService orderItemService = mock(OrderItemService.class);
        OrdersController controller = new OrdersController(ordersService, orderItemService);
        when(ordersService.removeByIds(any(Collection.class))).thenReturn(true);

        Result result = controller.batchDelete("1,2,3");

        ArgumentCaptor<Collection> captor = ArgumentCaptor.forClass(Collection.class);
        verify(ordersService).removeByIds(captor.capture());
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(captor.getValue()).containsExactly(1, 2, 3);
    }
}
