package com.pharmacy.controller;

import com.pharmacy.common.PageResult;
import com.pharmacy.common.Result;
import com.pharmacy.common.annotation.RequireRole;
import com.pharmacy.common.util.DataScope;
import com.pharmacy.dto.PurchasePlanDTO;
import com.pharmacy.entity.PurchasePlan;
import com.pharmacy.service.PurchasePlanService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 采购计划
 * <p>
 * 采购由仓管员发起(总仓库统一向供应商补货并入库), 系统管理员负责审批(计划转采购单),
 * 店长不参与采购, 缺货由总仓库调拨配送。
 */
@RestController
@RequestMapping("/purchasePlan")
@RequireRole({"admin", "warehouse"})
public class PurchasePlanController {

    @Resource
    private PurchasePlanService purchasePlanService;

    @GetMapping("/page")
    public Result<PageResult<PurchasePlan>> page(@RequestParam(defaultValue = "1") long page,
                                                 @RequestParam(defaultValue = "10") long size,
                                                 @RequestParam(required = false) String kw,
                                                 @RequestParam(required = false) Integer status,
                                                 @RequestParam(required = false) Long storeId) {
        Long scope = DataScope.storeId(storeId);
        return Result.ok(PageResult.of(purchasePlanService.pageQuery(page, size, kw, status, scope)));
    }

    @GetMapping("/{id}")
    public Result<PurchasePlan> detail(@PathVariable Long id) {
        PurchasePlan plan = purchasePlanService.detail(id);
        if (plan != null) {
            DataScope.checkStore(plan.getStoreId());
        }
        return Result.ok(plan);
    }

    @PostMapping
    @RequireRole({"admin", "warehouse"})
    public Result<?> create(@RequestBody PurchasePlanDTO dto) {
        if (!DataScope.isAdmin()) {
            dto.setStoreId(DataScope.currentStoreId());
        }
        purchasePlanService.createPlan(dto);
        return Result.ok();
    }

    @PutMapping("/submit/{id}")
    @RequireRole({"admin", "warehouse"})
    public Result<?> submit(@PathVariable Long id) {
        PurchasePlan plan = purchasePlanService.detail(id);
        if (plan != null) {
            DataScope.checkStore(plan.getStoreId());
        }
        purchasePlanService.submit(id);
        return Result.ok();
    }

    /**
     * 审批: 采购计划转采购单, 仅管理员可操作
     */
    @PutMapping("/convert/{id}")
    @RequireRole({"admin"})
    public Result<?> convert(@PathVariable Long id) {
        purchasePlanService.convert(id);
        return Result.ok();
    }

    @PutMapping("/cancel/{id}")
    @RequireRole({"admin", "warehouse"})
    public Result<?> cancel(@PathVariable Long id) {
        PurchasePlan plan = purchasePlanService.detail(id);
        if (plan != null) {
            DataScope.checkStore(plan.getStoreId());
        }
        purchasePlanService.cancel(id);
        return Result.ok();
    }
}
