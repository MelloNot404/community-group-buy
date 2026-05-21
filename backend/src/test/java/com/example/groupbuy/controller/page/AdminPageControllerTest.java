package com.example.groupbuy.controller.page;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class AdminPageControllerTest {

    @Test
    void returnsLoginIndexAndUserTemplates() {
        AdminPageController controller = new AdminPageController();

        assertThat(controller.login()).isEqualTo("admin/login");
        assertThat(controller.index()).isEqualTo("admin/index");
        assertThat(controller.user()).isEqualTo("admin/user");
    }

    @Test
    void goodsTypePageContainsManagementActions() throws IOException {
        String page = Files.readString(Path.of("src/main/resources/templates/admin/goods-type.html"));

        assertThat(page)
                .contains("/goodsType/list")
                .contains("/goodsType/add")
                .contains("/goodsType/get/")
                .contains("/goodsType/update")
                .contains("/goodsType/delete/")
                .contains("/goodsType/batchDelete/")
                .contains("name=\"name\"")
                .contains("name=\"sort\"")
                .contains("name=\"status\"");
    }

    @Test
    void goodsPageContainsManagementActionsAndTypeSelect() throws IOException {
        String page = Files.readString(Path.of("src/main/resources/templates/admin/goods.html"));

        assertThat(page)
                .contains("/goods/list")
                .contains("/goods/add")
                .contains("/goods/get/")
                .contains("/goods/update")
                .contains("/goods/uploadImage")
                .contains("/groupBuy/list")
                .contains("/goods/delete/")
                .contains("/goods/batchDelete/")
                .contains("/goodsType/list")
                .contains("uploadGoodsImage")
                .contains("name=\"syncGroupBuy\"")
                .contains("name=\"groupPrice\"")
                .contains("name=\"startTime\"")
                .contains("name=\"endTime\"")
                .contains("name=\"name\"")
                .contains("name=\"typeId\"")
                .contains("name=\"price\"")
                .contains("name=\"stock\"")
                .contains("name=\"imgUrl\"")
                .contains("name=\"description\"")
                .contains("name=\"status\"");
    }

    @Test
    void groupBuyPageContainsManagementActionsAndGoodsSelect() throws IOException {
        String page = Files.readString(Path.of("src/main/resources/templates/admin/group-buy.html"));

        assertThat(page)
                .contains("/groupBuy/list")
                .contains("/groupBuy/add")
                .contains("/groupBuy/get/")
                .contains("/groupBuy/update")
                .contains("/groupBuy/delete/")
                .contains("/groupBuy/batchDelete/")
                .contains("/goods/list")
                .contains("name=\"goodsId\"")
                .contains("name=\"groupPrice\"")
                .contains("name=\"startTime\"")
                .contains("name=\"endTime\"")
                .contains("name=\"status\"");
    }

    @Test
    void ordersPageContainsQueryUpdateAndDeleteActions() throws IOException {
        String page = Files.readString(Path.of("src/main/resources/templates/admin/orders.html"));

        assertThat(page)
                .contains("/orders/list")
                .contains("/orders/get/")
                .contains("/orders/update")
                .contains("/orders/delete/")
                .contains("name=\"orderNo\"")
                .contains("name=\"userId\"")
                .contains("name=\"totalPrice\"")
                .contains("name=\"status\"")
                .contains("name=\"receiverName\"")
                .contains("name=\"receiverPhone\"")
                .contains("name=\"address\"");
    }

    @Test
    void communityInfoPageContainsManagementActions() throws IOException {
        String page = Files.readString(Path.of("src/main/resources/templates/admin/community-info.html"));

        assertThat(page)
                .contains("/communityInfo/list")
                .contains("/communityInfo/add")
                .contains("/communityInfo/get/")
                .contains("/communityInfo/update")
                .contains("/communityInfo/delete/")
                .contains("/communityInfo/batchDelete/")
                .contains("name=\"title\"")
                .contains("name=\"content\"")
                .contains("name=\"imgUrl\"")
                .contains("name=\"status\"");
    }
}
