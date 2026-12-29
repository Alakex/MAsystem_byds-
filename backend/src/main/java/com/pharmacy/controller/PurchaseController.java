package com.pharmacy.controller;

import com.pharmacy.common.PageResult;
import com.pharmacy.common.Result;
import com.pharmacy.common.annotation.RequireRole;
import com.pharmacy.common.util.DataScope;
import com.pharmacy.dto.PurchaseOrderDTO;
import com.pharmacy.entity.PurchaseOrder;
import com.pharmacy.service.PurchaseOrderService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;

/**
 * 采购管理
 * <p>
 * 下单/取消由仓管员(总仓库)操作, 审核由系统管理员操作, 审核通过后仓管员确认入库。
 */
@RestController
@RequestMapping("/purchase")
@RequireRole({"admin", "warehouse"})
public class PurchaseController {

    @Resource
    private PurchaseOrderService purchaseOrderService;

    @GetMapping("/page")
    public Result<PageResult<PurchaseOrder>> page(@RequestParam(defaultValue = "1") long page,
                                                  @RequestParam(defaultValue = "10") long size,
                                                  @RequestParam(required = false) String kw,
                                                  @RequestParam(required = false) Integer status,
                                                  @RequestParam(required = false) Long storeId) {
        Long scope = DataScope.storeId(storeId);
        return Result.ok(PageResult.of(purchaseOrderService.pageQuery(page, size, kw, status, scope)));
    }

    @GetMapping("/{id}")
    public Result<PurchaseOrder> detail(@PathVariable Long id) {
        PurchaseOrder order = purchaseOrderService.getDetail(id);
        if (order != null) {
            DataScope.checkStore(order.getStoreId());
        }
        return Result.ok(order);
    }

    @PostMapping
    @RequireRole({"admin", "warehouse"})
    public Result<?> create(@RequestBody @Valid PurchaseOrderDTO dto) {
        if (!DataScope.isAdmin()) {
            dto.setStoreId(DataScope.currentStoreId());
        }
        purchaseOrderService.createOrder(dto);
        return Result.ok();
    }

    /**
     * 审核: 仅管理员可审批采购单
     */
    @PutMapping("/audit/{id}")
    @RequireRole({"admin"})
    public Result<?> audit(@PathVariable Long id) {
        purchaseOrderService.audit(id);
        return Result.ok();
    }

    /**
     * 入库确认: 由仓管员执行, 写入总仓库库存
     */
    @PutMapping("/confirm/{id}")
    @RequireRole({"admin", "warehouse"})
    public Result<?> confirm(@PathVariable Long id) {
        PurchaseOrder order = purchaseOrderService.getById(id);
        if (order != null) {
            DataScope.checkStore(order.getStoreId());
        }
        purchaseOrderService.confirm(id);
        return Result.ok();
    }

    @PutMapping("/cancel/{id}")
    @RequireRole({"admin", "warehouse"})
    public Result<?> cancel(@PathVariable Long id) {
        PurchaseOrder order = purchaseOrderService.getById(id);
        if (order != null) {
            DataScope.checkStore(order.getStoreId());
        }
        purchaseOrderService.cancel(id);
        return Result.ok();
    }
}
