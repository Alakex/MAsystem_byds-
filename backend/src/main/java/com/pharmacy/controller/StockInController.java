package com.pharmacy.controller;

import com.pharmacy.common.PageResult;
import com.pharmacy.common.Result;
import com.pharmacy.common.annotation.RequireRole;
import com.pharmacy.common.util.DataScope;
import com.pharmacy.entity.StockIn;
import com.pharmacy.service.StockInService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * 入库记录
 * <p>
 * 采购入库由总仓库(仓管员)执行, 因此入库记录只对管理员与仓管员开放。
 */
@RestController
@RequestMapping("/stockIn")
@RequireRole({"admin", "warehouse"})
public class StockInController {

    @Resource
    private StockInService stockInService;

    @GetMapping("/page")
    public Result<PageResult<StockIn>> page(@RequestParam(defaultValue = "1") long page,
                                            @RequestParam(defaultValue = "10") long size,
                                            @RequestParam(required = false) String kw,
                                            @RequestParam(required = false) Long storeId) {
        Long scope = DataScope.storeId(storeId);
        return Result.ok(PageResult.of(stockInService.pageQuery(page, size, kw, scope)));
    }
}
