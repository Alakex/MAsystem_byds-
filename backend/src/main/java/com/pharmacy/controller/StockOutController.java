package com.pharmacy.controller;

import com.pharmacy.common.PageResult;
import com.pharmacy.common.Result;
import com.pharmacy.common.annotation.RequireRole;
import com.pharmacy.entity.StockOut;
import com.pharmacy.service.StockOutService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 药品出库管理
 */
@RestController
@RequestMapping("/stockOut")
public class StockOutController {

    @Resource
    private StockOutService stockOutService;

    @GetMapping("/page")
    public Result<PageResult<StockOut>> page(@RequestParam(defaultValue = "1") long page,
                                             @RequestParam(defaultValue = "10") long size,
                                             @RequestParam(required = false) String kw,
                                             @RequestParam(required = false) Long storeId,
                                             @RequestParam(required = false) Integer outType) {
        return Result.ok(PageResult.of(stockOutService.pageQuery(page, size, kw, storeId, outType)));
    }

    @PostMapping
    @RequireRole({"admin", "manager"})
    public Result<?> create(@RequestBody StockOut body) {
        stockOutService.createOut(body);
        return Result.ok();
    }
}
