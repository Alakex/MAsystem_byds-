package com.pharmacy.controller;

import com.pharmacy.common.PageResult;
import com.pharmacy.common.Result;
import com.pharmacy.common.util.DataScope;
import com.pharmacy.dto.SaleReturnDTO;
import com.pharmacy.entity.SaleReturn;
import com.pharmacy.service.SaleReturnService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 销售退货
 */
@RestController
@RequestMapping("/saleReturn")
public class SaleReturnController {

    @Resource
    private SaleReturnService saleReturnService;

    @GetMapping("/page")
    public Result<PageResult<SaleReturn>> page(@RequestParam(defaultValue = "1") long page,
                                               @RequestParam(defaultValue = "10") long size,
                                               @RequestParam(required = false) String kw,
                                               @RequestParam(required = false) Long storeId) {
        return Result.ok(PageResult.of(saleReturnService.pageQuery(page, size, kw, DataScope.storeId(storeId))));
    }

    @GetMapping("/{id}")
    public Result<SaleReturn> detail(@PathVariable Long id) {
        SaleReturn ret = saleReturnService.detail(id);
        if (ret != null) {
            DataScope.checkStore(ret.getStoreId());
        }
        return Result.ok(ret);
    }

    @PostMapping
    public Result<?> create(@RequestBody SaleReturnDTO dto) {
        saleReturnService.createReturn(dto);
        return Result.ok();
    }
}
