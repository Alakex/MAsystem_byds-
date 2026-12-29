package com.pharmacy.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pharmacy.entity.StockIn;
import com.pharmacy.mapper.StockInMapper;
import com.pharmacy.service.StockInService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;

@Service
public class StockInServiceImpl extends ServiceImpl<StockInMapper, StockIn> implements StockInService {

    @Resource
    private StockInMapper stockInMapper;

    @Override
    public IPage<StockIn> pageQuery(long page, long size, String kw, Long storeId) {
        return stockInMapper.selectStockInPage(new Page<>(page, size), kw, storeId);
    }
}
