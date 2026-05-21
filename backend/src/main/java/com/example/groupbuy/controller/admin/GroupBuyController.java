package com.example.groupbuy.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.groupbuy.common.LayuiPageResult;
import com.example.groupbuy.common.Result;
import com.example.groupbuy.entity.GroupBuy;
import com.example.groupbuy.service.GroupBuyService;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/groupBuy")
public class GroupBuyController {
    private final GroupBuyService groupBuyService;

    public GroupBuyController(GroupBuyService groupBuyService) {
        this.groupBuyService = groupBuyService;
    }

    @GetMapping("/list")
    public LayuiPageResult<GroupBuy> list(Integer goodsId, Integer status,
                                          @RequestParam(defaultValue = "1") Integer page,
                                          @RequestParam(defaultValue = "10") Integer limit) {
        QueryWrapper<GroupBuy> wrapper = new QueryWrapper<>();
        wrapper.eq(goodsId != null, "goods_id", goodsId);
        wrapper.eq(status != null, "status", status);
        wrapper.orderByDesc("id");
        Page<GroupBuy> result = groupBuyService.page(new Page<>(page, limit), wrapper);
        return new LayuiPageResult<>(result.getTotal(), result.getRecords());
    }

    @PostMapping("/add")
    public Result add(GroupBuy groupBuy) {
        groupBuyService.save(groupBuy);
        return Result.success().msg("添加成功");
    }

    @GetMapping("/get/{id}")
    public Result get(@PathVariable Integer id) {
        return Result.success().data("info", groupBuyService.getById(id));
    }

    @PostMapping("/update")
    public Result update(GroupBuy groupBuy) {
        groupBuyService.updateById(groupBuy);
        return Result.success().msg("修改成功");
    }

    @GetMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        groupBuyService.removeById(id);
        return Result.success().msg("删除成功");
    }

    @DeleteMapping("/batchDelete/{ids}")
    public Result batchDelete(@PathVariable String ids) {
        List<Integer> idList = parseIds(ids);
        if (idList.isEmpty()) {
            return Result.error().msg("删除ID不能为空");
        }
        groupBuyService.removeByIds(idList);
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
}
