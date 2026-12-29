package com.pharmacy.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pharmacy.common.PageResult;
import com.pharmacy.common.Result;
import com.pharmacy.common.annotation.RequireRole;
import com.pharmacy.entity.Store;
import com.pharmacy.service.StoreService;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 门店管理
 */
@RestController
@RequestMapping("/store")
public class StoreController {

    @Resource
    private StoreService storeService;

    @GetMapping("/page")
    public Result<PageResult<Store>> page(@RequestParam(defaultValue = "1") long page,
                                          @RequestParam(defaultValue = "10") long size,
                                          @RequestParam(required = false) String kw) {
        LambdaQueryWrapper<Store> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(kw)) {
            wrapper.like(Store::getStoreName, kw).or().like(Store::getStoreCode, kw);
        }
        wrapper.orderByAsc(Store::getId);
        return Result.ok(PageResult.of(storeService.page(new Page<>(page, size), wrapper)));
    }

    @GetMapping("/list")
    public Result<List<Store>> list() {
        return Result.ok(storeService.list(new LambdaQueryWrapper<Store>()
                .eq(Store::getStatus, 1).orderByAsc(Store::getId)));
    }

    @PostMapping
    @RequireRole("admin")
    public Result<?> add(@RequestBody Store store) {
        storeService.save(store);
        return Result.ok();
    }

    @PutMapping
    @RequireRole("admin")
    public Result<?> update(@RequestBody Store store) {
        storeService.updateById(store);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @RequireRole("admin")
    public Result<?> delete(@PathVariable Long id) {
        storeService.removeById(id);
        return Result.ok();
    }
}
