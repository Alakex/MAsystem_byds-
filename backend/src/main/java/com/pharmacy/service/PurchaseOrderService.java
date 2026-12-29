package com.pharmacy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pharmacy.dto.PurchaseOrderDTO;
import com.pharmacy.entity.PurchaseOrder;

public interface PurchaseOrderService extends IService<PurchaseOrder> {

    IPage<PurchaseOrder> pageQuery(long page, long size, String kw, Integer status, Long storeId);

    boolean createOrder(PurchaseOrderDTO dto);

    boolean audit(Long id);

    boolean confirm(Long id);

    boolean cancel(Long id);

    PurchaseOrder getDetail(Long id);
}
