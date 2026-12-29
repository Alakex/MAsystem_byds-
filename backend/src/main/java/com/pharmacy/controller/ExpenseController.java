package com.pharmacy.controller;

import com.pharmacy.common.PageResult;
import com.pharmacy.common.Result;
import com.pharmacy.common.annotation.RequireRole;
import com.pharmacy.common.exception.BusinessException;
import com.pharmacy.common.util.DataScope;
import com.pharmacy.entity.ExpenseRecord;
import com.pharmacy.service.ExpenseRecordService;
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
 * 费用报销
 */
@RestController
@RequestMapping("/expense")
@RequireRole({"admin", "manager"})
public class ExpenseController {

    @Resource
    private ExpenseRecordService expenseRecordService;

    @GetMapping("/page")
    public Result<PageResult<ExpenseRecord>> page(@RequestParam(defaultValue = "1") long page,
                                                  @RequestParam(defaultValue = "10") long size,
                                                  @RequestParam(required = false) String kw,
                                                  @RequestParam(required = false) Integer status,
                                                  @RequestParam(required = false) String expenseType) {
        return Result.ok(PageResult.of(expenseRecordService.pageQuery(page, size, kw, status, expenseType,
                DataScope.storeId(null))));
    }

    @PostMapping
    public Result<?> create(@RequestBody ExpenseRecord body) {
        if (!DataScope.isAdmin()) {
            body.setStoreId(DataScope.currentStoreId());
        }
        expenseRecordService.create(body);
        return Result.ok();
    }

    /** 非管理员只能操作本门店的报销单 */
    private void checkOwn(Long id) {
        ExpenseRecord e = expenseRecordService.getById(id);
        if (e == null) {
            throw new BusinessException("报销单不存在");
        }
        DataScope.checkStore(e.getStoreId());
    }

    @PutMapping("/approve/{id}")
    public Result<?> approve(@PathVariable Long id) {
        checkOwn(id);
        expenseRecordService.approve(id);
        return Result.ok();
    }

    @PutMapping("/reject/{id}")
    public Result<?> reject(@PathVariable Long id) {
        checkOwn(id);
        expenseRecordService.reject(id);
        return Result.ok();
    }

    @PutMapping("/pay/{id}")
    public Result<?> pay(@PathVariable Long id) {
        checkOwn(id);
        expenseRecordService.pay(id);
        return Result.ok();
    }
}
