package com.pharmacy.controller;

import com.pharmacy.common.PageResult;
import com.pharmacy.common.Result;
import com.pharmacy.common.util.DataScope;
import com.pharmacy.dto.SaleOrderDTO;
import com.pharmacy.entity.SaleOrder;
import com.pharmacy.service.SaleOrderService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;

/**
 * 销售管理
 */
@RestController
@RequestMapping("/sale")
public class SaleController {

    @Resource
    private SaleOrderService saleOrderService;

    @GetMapping("/page")
    public Result<PageResult<SaleOrder>> page(@RequestParam(defaultValue = "1") long page,
                                              @RequestParam(defaultValue = "10") long size,
                                              @RequestParam(required = false) String kw,
                                              @RequestParam(required = false) Long storeId,
                                              @RequestParam(required = false) String startDate,
                                              @RequestParam(required = false) String endDate) {
        // 数据权限: 店长/店员只能看到本门店的销售记录, 管理员可看全部门店
        return Result.ok(PageResult.of(saleOrderService.pageQuery(page, size, kw,
                DataScope.storeId(storeId), startDate, endDate)));
    }

    @GetMapping("/{id}")
    public Result<SaleOrder> detail(@PathVariable Long id) {
        SaleOrder order = saleOrderService.getDetail(id);
        if (order != null) {
            DataScope.checkStore(order.getStoreId());
        }
        return Result.ok(order);
    }

    @PostMapping
    public Result<?> create(@RequestBody @Valid SaleOrderDTO dto) {
        saleOrderService.createSale(dto);
        return Result.ok();
    }
}
