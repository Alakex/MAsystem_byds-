package com.pharmacy.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pharmacy.common.PageResult;
import com.pharmacy.common.Result;
import com.pharmacy.common.annotation.RequireRole;
import com.pharmacy.entity.MemberActivity;
import com.pharmacy.service.MemberActivityService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * 会员优惠活动
 */
@RestController
@RequestMapping("/activity")
public class ActivityController {

    @Resource
    private MemberActivityService memberActivityService;

    @GetMapping("/page")
    public Result<PageResult<MemberActivity>> page(@RequestParam(defaultValue = "1") long page,
                                                   @RequestParam(defaultValue = "10") long size,
                                                   @RequestParam(required = false) String kw) {
        return Result.ok(PageResult.of(memberActivityService.pageQuery(page, size, kw)));
    }

    @GetMapping("/list")
    public Result<List<MemberActivity>> list() {
        LocalDate now = LocalDate.now();
        List<MemberActivity> list = memberActivityService.list(new LambdaQueryWrapper<MemberActivity>()
                .eq(MemberActivity::getStatus, 1)
                .le(MemberActivity::getStartDate, now)
                .ge(MemberActivity::getEndDate, now)
                .orderByDesc(MemberActivity::getId));
        return Result.ok(list);
    }

    @PostMapping
    @RequireRole({"admin", "manager"})
    public Result<?> add(@RequestBody MemberActivity activity) {
        memberActivityService.save(activity);
        return Result.ok();
    }

    @PutMapping
    @RequireRole({"admin", "manager"})
    public Result<?> update(@RequestBody MemberActivity activity) {
        memberActivityService.updateById(activity);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @RequireRole({"admin", "manager"})
    public Result<?> delete(@PathVariable Long id) {
        memberActivityService.removeById(id);
        return Result.ok();
    }
}
