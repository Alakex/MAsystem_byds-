package com.pharmacy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pharmacy.dto.SaleOrderDTO;
import com.pharmacy.entity.SaleOrder;

import java.util.List;
import java.util.Map;

public interface SaleOrderService extends IService<SaleOrder> {

    IPage<SaleOrder> pageQuery(long page, long size, String kw, Long storeId, String startDate, String endDate);

    boolean createSale(SaleOrderDTO dto);

    SaleOrder getDetail(Long id);

    /** 导出用销售明细(一个药品一行) */
    List<Map<String, Object>> exportDetail(String kw, Long storeId, String startDate, String endDate);
}
