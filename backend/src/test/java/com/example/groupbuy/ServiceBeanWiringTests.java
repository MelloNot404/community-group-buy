package com.example.groupbuy;

import com.example.groupbuy.service.CommunityInfoService;
import com.example.groupbuy.service.GoodsService;
import com.example.groupbuy.service.GoodsTypeService;
import com.example.groupbuy.service.GroupBuyService;
import com.example.groupbuy.service.OrderItemService;
import com.example.groupbuy.service.OrdersService;
import com.example.groupbuy.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ServiceBeanWiringTests {

    @Autowired
    private UserService userService;

    @Autowired
    private GoodsTypeService goodsTypeService;

    @Autowired
    private GoodsService goodsService;

    @Autowired
    private GroupBuyService groupBuyService;

    @Autowired
    private OrdersService ordersService;

    @Autowired
    private OrderItemService orderItemService;

    @Autowired
    private CommunityInfoService communityInfoService;

    @Test
    void allCoreServicesAreRegistered() {
        assertThat(userService).isNotNull();
        assertThat(goodsTypeService).isNotNull();
        assertThat(goodsService).isNotNull();
        assertThat(groupBuyService).isNotNull();
        assertThat(ordersService).isNotNull();
        assertThat(orderItemService).isNotNull();
        assertThat(communityInfoService).isNotNull();
    }
}
