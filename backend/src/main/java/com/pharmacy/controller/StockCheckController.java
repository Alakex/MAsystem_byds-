package com.pharmacy.controller;

import com.pharmacy.common.PageResult;
import com.pharmacy.common.Result;
import com.pharmacy.common.annotation.RequireRole;
import com.pharmacy.common.util.DataScope;
import com.pharmacy.entity.StockCheck;
import com.pharmacy.entity.StockCheckItem;
import com.pharmacy.service.StockCheckService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 库存盘点
 */
@RestController
@RequestMapping("/stockCheck")
public class StockCheckController {

    @Resource
    private StockCheckService stockCheckService;

    @GetMapping("/page")
    public Result<PageResult<StockCheck>> page(@RequestParam(defaultValue = "1") long page,
                                               @RequestParam(defaultValue = "10") long size,
                                               @RequestParam(required = false) String kw,
                                               @RequestParam(required = false) Long storeId,
                                               @RequestParam(required = false) Integer status) {
        return Result.ok(PageResult.of(stockCheckService.pageQuery(page, size, kw,
                DataScope.storeId(storeId), status)));
    }

    @GetMapping("/{id}")
    public Result<StockCheck> detail(@PathVariable Long id) {
        StockCheck check = stockCheckService.detail(id);
        if (check != null) {
            DataScope.checkStore(check.getStoreId());
        }
        return Result.ok(check);
    }

    @PostMapping
    @RequireRole({"admin", "manager", "warehouse"})
    public Result<?> create(@RequestBody StockCheck body) {
        // 非管理员只能对本门店(仓库)发起盘点
        Long storeId = DataScope.isAdmin() ? body.getStoreId() : DataScope.currentStoreId();
        stockCheckService.createCheck(storeId, body.getRemark());
        return Result.ok();
    }

    @PutMapping("/items/{id}")
    @RequireRole({"admin", "manager", "warehouse"})
    public Result<?> updateItems(@PathVariable Long id, @RequestBody List<StockCheckItem> items) {
        DataScope.checkStore(stockCheckService.detail(id).getStoreId());
        stockCheckService.updateItems(id, items);
        return Result.ok();
    }

    @PutMapping("/confirm/{id}")
    @RequireRole({"admin", "manager", "warehouse"})
    public Result<?> confirm(@PathVariable Long id) {
        DataScope.checkStore(stockCheckService.detail(id).getStoreId());
        stockCheckService.confirm(id);
        return Result.ok();
    }

    @PutMapping("/cancel/{id}")
    @RequireRole({"admin", "manager", "warehouse"})
    public Result<?> cancel(@PathVariable Long id) {
        DataScope.checkStore(stockCheckService.detail(id).getStoreId());
        stockCheckService.cancel(id);
        return Result.ok();
    }
}
