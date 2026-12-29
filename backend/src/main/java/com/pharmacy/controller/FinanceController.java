package com.pharmacy.controller;

import com.pharmacy.common.PageResult;
import com.pharmacy.common.Result;
import com.pharmacy.common.annotation.RequireRole;
import com.pharmacy.common.util.DataScope;
import com.pharmacy.entity.PaymentRecord;
import com.pharmacy.service.PaymentRecordService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 财务管理: 收付款 / 对账 / 报表
 */
@RestController
@RequestMapping("/finance")
@RequireRole({"admin", "manager"})
public class FinanceController {

    @Resource
    private PaymentRecordService paymentRecordService;

    @GetMapping("/page")
    public Result<PageResult<PaymentRecord>> page(@RequestParam(defaultValue = "1") long page,
                                                  @RequestParam(defaultValue = "10") long size,
                                                  @RequestParam(required = false) Integer type,
                                                  @RequestParam(required = false) Integer bizType,
                                                  @RequestParam(required = false) String kw) {
        // 管理员看全部, 店长只看本店(操作人/销售单/采购单归属本店)
        return Result.ok(PageResult.of(paymentRecordService.pageQuery(page, size, type, bizType, kw, DataScope.storeId(null))));
    }

    @PostMapping
    public Result<?> create(@RequestBody PaymentRecord body) {
        paymentRecordService.createPayment(body);
        return Result.ok();
    }

    @GetMapping("/reconcile")
    public Result<List<Map<String, Object>>> reconcile() {
        return Result.ok(paymentRecordService.reconcile(DataScope.storeId(null)));
    }

    @GetMapping("/report")
    public Result<Map<String, Object>> report() {
        return Result.ok(paymentRecordService.report(DataScope.storeId(null)));
    }
}
