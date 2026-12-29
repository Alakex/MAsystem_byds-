package com.pharmacy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pharmacy.entity.StockOut;

public interface StockOutService extends IService<StockOut> {

    IPage<StockOut> pageQuery(long page, long size, String kw, Long storeId, Integer outType);

    boolean createOut(StockOut body);
}
