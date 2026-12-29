package com.pharmacy.controller;

import com.pharmacy.common.Result;
import com.pharmacy.common.annotation.RequireRole;
import com.pharmacy.entity.DrugCategory;
import com.pharmacy.service.DrugCategoryService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 药品分类管理
 */
@RestController
@RequestMapping("/category")
public class CategoryController {

    @Resource
    private DrugCategoryService categoryService;

    @GetMapping("/tree")
    public Result<List<DrugCategory>> tree() {
        return Result.ok(categoryService.listTree());
    }

    @PostMapping
    @RequireRole({"admin", "manager"})
    public Result<?> add(@RequestBody DrugCategory category) {
        categoryService.save(category);
        return Result.ok();
    }

    @PutMapping
    @RequireRole({"admin", "manager"})
    public Result<?> update(@RequestBody DrugCategory category) {
        categoryService.updateById(category);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @RequireRole({"admin", "manager"})
    public Result<?> delete(@PathVariable Long id) {
        categoryService.removeById(id);
        return Result.ok();
    }
}
