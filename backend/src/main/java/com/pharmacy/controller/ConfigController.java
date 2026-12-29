package com.pharmacy.controller;

import com.pharmacy.common.PageResult;
import com.pharmacy.common.Result;
import com.pharmacy.common.annotation.RequireRole;
import com.pharmacy.entity.SysConfig;
import com.pharmacy.service.SysConfigService;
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

/**
 * 系统参数配置(仅管理员)
 */
@RestController
@RequestMapping("/config")
@RequireRole("admin")
public class ConfigController {

    @Resource
    private SysConfigService sysConfigService;

    @GetMapping("/page")
    public Result<PageResult<SysConfig>> page(@RequestParam(defaultValue = "1") long page,
                                              @RequestParam(defaultValue = "10") long size,
                                              @RequestParam(required = false) String kw) {
        return Result.ok(PageResult.of(sysConfigService.pageQuery(page, size, kw)));
    }

    @PostMapping
    public Result<?> add(@RequestBody SysConfig config) {
        sysConfigService.save(config);
        return Result.ok();
    }

    @PutMapping
    public Result<?> update(@RequestBody SysConfig config) {
        sysConfigService.updateById(config);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        sysConfigService.removeById(id);
        return Result.ok();
    }
}
