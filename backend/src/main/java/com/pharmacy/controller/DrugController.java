package com.pharmacy.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pharmacy.common.PageResult;
import com.pharmacy.common.Result;
import com.pharmacy.common.annotation.RequireRole;
import com.pharmacy.entity.Drug;
import com.pharmacy.service.DrugService;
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
 * 药品档案管理
 */
@RestController
@RequestMapping("/drug")
public class DrugController {

    @Resource
    private DrugService drugService;

    @GetMapping("/page")
    public Result<PageResult<Drug>> page(@RequestParam(defaultValue = "1") long page,
                                         @RequestParam(defaultValue = "10") long size,
                                         @RequestParam(required = false) String kw,
                                         @RequestParam(required = false) Long categoryId,
                                         @RequestParam(required = false) Integer status) {
        return Result.ok(PageResult.of(drugService.pageQuery(page, size, kw, categoryId, status)));
    }

    @GetMapping("/list")
    public Result<List<Drug>> list(@RequestParam(required = false) String kw) {
        LambdaQueryWrapper<Drug> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Drug::getStatus, 1);
        if (StringUtils.hasText(kw)) {
            wrapper.and(w -> w.like(Drug::getDrugName, kw).or().like(Drug::getDrugCode, kw));
        }
        wrapper.orderByDesc(Drug::getId);
        return Result.ok(drugService.list(wrapper));
    }

    @GetMapping("/{id}")
    public Result<Drug> getById(@PathVariable Long id) {
        return Result.ok(drugService.getById(id));
    }

    @PostMapping
    @RequireRole({"admin", "manager"})
    public Result<?> add(@RequestBody Drug drug) {
        drugService.save(drug);
        return Result.ok();
    }

    @PutMapping
    @RequireRole({"admin", "manager"})
    public Result<?> update(@RequestBody Drug drug) {
        drugService.updateById(drug);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @RequireRole({"admin", "manager"})
    public Result<?> delete(@PathVariable Long id) {
        drugService.removeById(id);
        return Result.ok();
    }
}
