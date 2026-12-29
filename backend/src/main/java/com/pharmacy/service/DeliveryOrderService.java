package com.pharmacy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pharmacy.entity.DeliveryOrder;

public interface DeliveryOrderService extends IService<DeliveryOrder> {

    IPage<DeliveryOrder> pageQuery(long page, long size, Integer type, Integer status, String kw, Long storeId);

    boolean createOrder(DeliveryOrder body);

    /**
     * 仓库向门店发货: 创建调拨单并立即出库(总仓库专用)
     */
    DeliveryOrder transferOut(DeliveryOrder body);

    boolean outbound(Long id);

    boolean receive(Long id);

    boolean cancel(Long id);

    DeliveryOrder detail(Long id);
}
