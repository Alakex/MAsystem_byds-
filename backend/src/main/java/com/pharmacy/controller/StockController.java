package com.pharmacy.controller;

import com.pharmacy.common.PageResult;
import com.pharmacy.common.Result;
import com.pharmacy.common.util.DataScope;
import com.pharmacy.entity.Stock;
import com.pharmacy.service.StockService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * 库存查询
 */
@RestController
@RequestMapping("/stock")
public class StockController {

    @Resource
    private StockService stockService;

    @GetMapping("/page")
    public Result<PageResult<Stock>> page(@RequestParam(defaultValue = "1") long page,
                                          @RequestParam(defaultValue = "10") long size,
                                          @RequestParam(required = false) String kw,
                                          @RequestParam(required = false) Long storeId,
                                          @RequestParam(required = false) Integer expiryStatus,
                                          @RequestParam(required = false) Boolean warningOnly) {
        return Result.ok(PageResult.of(stockService.pageQuery(page, size, kw,
                DataScope.storeId(storeId), expiryStatus, warningOnly)));
    }
}
