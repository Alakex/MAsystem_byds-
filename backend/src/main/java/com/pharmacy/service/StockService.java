package com.pharmacy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pharmacy.entity.Stock;

public interface StockService extends IService<Stock> {

    IPage<Stock> pageQuery(long page, long size, String kw, Long storeId, Integer expiryStatus, Boolean warningOnly);
}
