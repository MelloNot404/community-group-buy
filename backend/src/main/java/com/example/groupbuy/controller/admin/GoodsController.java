package com.example.groupbuy.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.groupbuy.common.LayuiPageResult;
import com.example.groupbuy.common.Result;
import com.example.groupbuy.entity.Goods;
import com.example.groupbuy.entity.GroupBuy;
import com.example.groupbuy.service.GoodsService;
import com.example.groupbuy.service.GroupBuyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/goods")
public class GoodsController {
    private static final Set<String> ALLOWED_IMAGE_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".gif", ".webp");

    private final GoodsService goodsService;
    private final GroupBuyService groupBuyService;
    private final Path imageUploadPath;

    @Autowired
    public GoodsController(GoodsService goodsService, GroupBuyService groupBuyService) {
        this(goodsService, groupBuyService, Path.of(System.getProperty("user.dir"), "uploads", "images"));
    }

    GoodsController(GoodsService goodsService, GroupBuyService groupBuyService, Path imageUploadPath) {
        this.goodsService = goodsService;
        this.groupBuyService = groupBuyService;
        this.imageUploadPath = imageUploadPath;
    }

    @GetMapping("/list")
    public LayuiPageResult<Goods> list(String name, Integer typeId,
                                       @RequestParam(defaultValue = "1") Integer page,
                                       @RequestParam(defaultValue = "10") Integer limit) {
        QueryWrapper<Goods> wrapper = new QueryWrapper<>();
        wrapper.like(name != null && !name.isBlank(), "name", name);
        wrapper.eq(typeId != null, "type_id", typeId);
        wrapper.orderByDesc("create_time");
        Page<Goods> result = goodsService.page(new Page<>(page, limit), wrapper);
        return new LayuiPageResult<>(result.getTotal(), result.getRecords());
    }

    @PostMapping("/add")
    public Result add(Goods goods,
                      @RequestParam(required = false) String syncGroupBuy,
                      @RequestParam(required = false) BigDecimal groupPrice,
                      @RequestParam(required = false) String startTime,
                      @RequestParam(required = false) String endTime) {
        goodsService.save(goods);
        Result groupBuyResult = saveOrUpdateGroupBuyIfNeeded(goods.getId(), syncGroupBuy, groupPrice, startTime, endTime);
        if (groupBuyResult != null) {
            return groupBuyResult;
        }
        return Result.success().msg("添加成功");
    }

    @GetMapping("/get/{id}")
    public Result get(@PathVariable Integer id) {
        return Result.success().data("info", goodsService.getById(id));
    }

    @PostMapping("/update")
    public Result update(Goods goods,
                         @RequestParam(required = false) String syncGroupBuy,
                         @RequestParam(required = false) BigDecimal groupPrice,
                         @RequestParam(required = false) String startTime,
                         @RequestParam(required = false) String endTime) {
        goodsService.updateById(goods);
        Result groupBuyResult = saveOrUpdateGroupBuyIfNeeded(goods.getId(), syncGroupBuy, groupPrice, startTime, endTime);
        if (groupBuyResult != null) {
            return groupBuyResult;
        }
        return Result.success().msg("修改成功");
    }

    @PostMapping("/uploadImage")
    public Result uploadImage(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return Result.error().msg("image file is required");
        }

        String extension = getExtension(file.getOriginalFilename());
        if (!ALLOWED_IMAGE_EXTENSIONS.contains(extension)) {
            return Result.error().msg("only image files are allowed");
        }

        try {
            Files.createDirectories(imageUploadPath);
            String filename = UUID.randomUUID().toString().replace("-", "") + extension;
            Path target = imageUploadPath.resolve(filename).normalize();
            file.transferTo(target);
            return Result.success().msg("upload success").data("url", "/uploads/images/" + filename);
        } catch (IOException ex) {
            return Result.error().msg("image upload failed");
        }
    }

    @GetMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        goodsService.removeById(id);
        return Result.success().msg("删除成功");
    }

    @DeleteMapping("/batchDelete/{ids}")
    public Result batchDelete(@PathVariable String ids) {
        List<Integer> idList = parseIds(ids);
        if (idList.isEmpty()) {
            return Result.error().msg("删除ID不能为空");
        }
        goodsService.removeByIds(idList);
        return Result.success().msg("批量删除成功");
    }

    private List<Integer> parseIds(String ids) {
        if (ids == null || ids.isBlank()) {
            return List.of();
        }
        return Arrays.stream(ids.split(","))
                .map(String::trim)
                .filter(id -> !id.isEmpty())
                .map(Integer::parseInt)
                .toList();
    }

    private Result saveOrUpdateGroupBuyIfNeeded(Integer goodsId, String syncGroupBuy,
                                                BigDecimal groupPrice, String startTime, String endTime) {
        if (!isChecked(syncGroupBuy)) {
            return null;
        }
        if (goodsId == null) {
            return Result.error().msg("商品ID不能为空");
        }
        if (groupPrice == null || groupPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return Result.error().msg("团购价必须大于0");
        }
        if (startTime == null || startTime.isBlank() || endTime == null || endTime.isBlank()) {
            return Result.error().msg("团购开始和结束时间不能为空");
        }

        GroupBuy groupBuy = groupBuyService.getOne(new QueryWrapper<GroupBuy>()
                .eq("goods_id", goodsId)
                .orderByDesc("id")
                .last("limit 1"), false);
        if (groupBuy == null) {
            groupBuy = new GroupBuy();
            groupBuy.setGoodsId(goodsId);
        }
        groupBuy.setGroupPrice(groupPrice);
        groupBuy.setStartTime(parseDateTime(startTime));
        groupBuy.setEndTime(parseDateTime(endTime));
        groupBuy.setStatus(1);
        if (groupBuy.getId() == null) {
            groupBuyService.save(groupBuy);
        } else {
            groupBuyService.updateById(groupBuy);
        }
        return null;
    }

    private boolean isChecked(String value) {
        return "1".equals(value) || "true".equalsIgnoreCase(value) || "on".equalsIgnoreCase(value);
    }

    private LocalDateTime parseDateTime(String value) {
        return LocalDateTime.parse(value.trim().replace(" ", "T"));
    }

    private String getExtension(String filename) {
        if (filename == null) {
            return "";
        }
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex < 0) {
            return "";
        }
        return filename.substring(dotIndex).toLowerCase();
    }
}
