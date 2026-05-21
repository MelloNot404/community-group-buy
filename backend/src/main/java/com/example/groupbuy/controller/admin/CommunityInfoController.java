package com.example.groupbuy.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.groupbuy.common.LayuiPageResult;
import com.example.groupbuy.common.Result;
import com.example.groupbuy.entity.CommunityInfo;
import com.example.groupbuy.service.CommunityInfoService;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/communityInfo")
public class CommunityInfoController {
    private final CommunityInfoService communityInfoService;

    public CommunityInfoController(CommunityInfoService communityInfoService) {
        this.communityInfoService = communityInfoService;
    }

    @GetMapping("/list")
    public LayuiPageResult<CommunityInfo> list(String title,
                                               @RequestParam(defaultValue = "1") Integer page,
                                               @RequestParam(defaultValue = "10") Integer limit) {
        QueryWrapper<CommunityInfo> wrapper = new QueryWrapper<>();
        wrapper.like(title != null && !title.isBlank(), "title", title);
        wrapper.orderByDesc("create_time");
        Page<CommunityInfo> result = communityInfoService.page(new Page<>(page, limit), wrapper);
        return new LayuiPageResult<>(result.getTotal(), result.getRecords());
    }

    @PostMapping("/add")
    public Result add(CommunityInfo communityInfo) {
        communityInfoService.save(communityInfo);
        return Result.success().msg("添加成功");
    }

    @GetMapping("/get/{id}")
    public Result get(@PathVariable Integer id) {
        return Result.success().data("info", communityInfoService.getById(id));
    }

    @PostMapping("/update")
    public Result update(CommunityInfo communityInfo) {
        communityInfoService.updateById(communityInfo);
        return Result.success().msg("修改成功");
    }

    @GetMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        communityInfoService.removeById(id);
        return Result.success().msg("删除成功");
    }

    @DeleteMapping("/batchDelete/{ids}")
    public Result batchDelete(@PathVariable String ids) {
        List<Integer> idList = parseIds(ids);
        if (idList.isEmpty()) {
            return Result.error().msg("删除ID不能为空");
        }
        communityInfoService.removeByIds(idList);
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
