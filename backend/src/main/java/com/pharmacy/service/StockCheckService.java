package com.pharmacy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pharmacy.entity.StockCheck;
import com.pharmacy.entity.StockCheckItem;

import java.util.List;

public interface StockCheckService extends IService<StockCheck> {

    IPage<StockCheck> pageQuery(long page, long size, String kw, Long storeId, Integer status);

    boolean createCheck(Long storeId, String remark);

    boolean updateItems(Long checkId, List<StockCheckItem> items);

    boolean confirm(Long id);

    boolean cancel(Long id);

    StockCheck detail(Long id);
}
