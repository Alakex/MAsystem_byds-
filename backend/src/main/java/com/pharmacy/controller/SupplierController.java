package com.pharmacy.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pharmacy.common.PageResult;
import com.pharmacy.common.Result;
import com.pharmacy.common.annotation.RequireRole;
import com.pharmacy.entity.Supplier;
import com.pharmacy.service.SupplierService;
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
 * 供应商管理
 */
@RestController
@RequestMapping("/supplier")
public class SupplierController {

    @Resource
    private SupplierService supplierService;

    @GetMapping("/page")
    public Result<PageResult<Supplier>> page(@RequestParam(defaultValue = "1") long page,
                                             @RequestParam(defaultValue = "10") long size,
                                             @RequestParam(required = false) String kw) {
        LambdaQueryWrapper<Supplier> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(kw)) {
            wrapper.like(Supplier::getSupplierName, kw).or().like(Supplier::getContact, kw);
        }
        wrapper.orderByDesc(Supplier::getId);
        return Result.ok(PageResult.of(supplierService.page(new Page<>(page, size), wrapper)));
    }

    @GetMapping("/list")
    public Result<List<Supplier>> list() {
        return Result.ok(supplierService.list(new LambdaQueryWrapper<Supplier>()
                .eq(Supplier::getStatus, 1).orderByAsc(Supplier::getId)));
    }

    @PostMapping
    @RequireRole({"admin", "warehouse"})
    public Result<?> add(@RequestBody Supplier supplier) {
        supplierService.save(supplier);
        return Result.ok();
    }

    @PutMapping
    @RequireRole({"admin", "warehouse"})
    public Result<?> update(@RequestBody Supplier supplier) {
        supplierService.updateById(supplier);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @RequireRole({"admin", "warehouse"})
    public Result<?> delete(@PathVariable Long id) {
        supplierService.removeById(id);
        return Result.ok();
    }
}
