package com.pharmacy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pharmacy.entity.StockIn;

public interface StockInService extends IService<StockIn> {

    IPage<StockIn> pageQuery(long page, long size, String kw, Long storeId);
}
