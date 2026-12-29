package com.pharmacy.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pharmacy.entity.Stock;
import com.pharmacy.mapper.StockMapper;
import com.pharmacy.service.StockService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;

@Service
public class StockServiceImpl extends ServiceImpl<StockMapper, Stock> implements StockService {

    @Resource
    private StockMapper stockMapper;

    @Override
    public IPage<Stock> pageQuery(long page, long size, String kw, Long storeId, Integer expiryStatus, Boolean warningOnly) {
        return stockMapper.selectStockPage(new Page<>(page, size), kw, storeId, expiryStatus, warningOnly);
    }
}
