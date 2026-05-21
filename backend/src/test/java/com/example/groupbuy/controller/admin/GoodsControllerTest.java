package com.example.groupbuy.controller.admin;

import com.example.groupbuy.common.Result;
import com.example.groupbuy.entity.Goods;
import com.example.groupbuy.entity.GroupBuy;
import com.example.groupbuy.service.GoodsService;
import com.example.groupbuy.service.GroupBuyService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GoodsControllerTest {

    @TempDir
    Path tempDir;

    @Test
    void uploadImageSavesFileAndReturnsPublicUrl() throws Exception {
        GoodsController controller = new GoodsController(mock(GoodsService.class), mock(GroupBuyService.class), tempDir);
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "tomato.png",
                "image/png",
                "image-bytes".getBytes()
        );

        Result result = controller.uploadImage(file);

        String url = (String) result.getData().get("url");
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(url).startsWith("/uploads/images/").endsWith(".png");
        assertThat(Files.exists(tempDir.resolve(Path.of(url).getFileName()))).isTrue();
    }

    @Test
    void uploadImageRejectsUnsupportedFileType() {
        GoodsController controller = new GoodsController(mock(GoodsService.class), mock(GroupBuyService.class), tempDir);
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "readme.txt",
                "text/plain",
                "not-image".getBytes()
        );

        Result result = controller.uploadImage(file);

        assertThat(result.getCode()).isEqualTo(500);
        assertThat(result.getMsg()).contains("image");
    }

    @Test
    void addCreatesGroupBuyWhenRequested() {
        GoodsService goodsService = mock(GoodsService.class);
        GroupBuyService groupBuyService = mock(GroupBuyService.class);
        GoodsController controller = new GoodsController(goodsService, groupBuyService, tempDir);
        Goods goods = new Goods();
        goods.setName("测试商品");
        doAnswer(invocation -> {
            Goods saved = invocation.getArgument(0);
            saved.setId(88);
            return true;
        }).when(goodsService).save(any(Goods.class));

        Result result = controller.add(goods, "1", new BigDecimal("9.90"),
                "2026-05-21T08:00", "2026-06-21T22:00");

        assertThat(result.getCode()).isEqualTo(200);
        verify(groupBuyService).save(any(GroupBuy.class));
    }

    @Test
    void updateRefreshesExistingGroupBuyWhenRequested() {
        GoodsService goodsService = mock(GoodsService.class);
        GroupBuyService groupBuyService = mock(GroupBuyService.class);
        GoodsController controller = new GoodsController(goodsService, groupBuyService, tempDir);
        Goods goods = new Goods();
        goods.setId(12);
        GroupBuy existing = new GroupBuy();
        existing.setId(5);
        existing.setGoodsId(12);
        when(groupBuyService.getOne(any(), eq(false))).thenReturn(existing);

        Result result = controller.update(goods, "1", new BigDecimal("19.90"),
                "2026-05-21T08:00", "2026-06-21T22:00");

        assertThat(result.getCode()).isEqualTo(200);
        verify(groupBuyService).updateById(any(GroupBuy.class));
        assertThat(existing.getGroupPrice()).isEqualByComparingTo("19.90");
        assertThat(existing.getStatus()).isEqualTo(1);
        assertThat(existing.getStartTime()).isEqualTo(LocalDateTime.of(2026, 5, 21, 8, 0));
    }
}
