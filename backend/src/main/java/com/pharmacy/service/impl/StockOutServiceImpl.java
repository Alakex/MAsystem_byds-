package com.pharmacy.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pharmacy.common.exception.BusinessException;
import com.pharmacy.common.util.UserContext;
import com.pharmacy.entity.Drug;
import com.pharmacy.entity.Stock;
import com.pharmacy.entity.StockOut;
import com.pharmacy.mapper.StockOutMapper;
import com.pharmacy.service.DrugService;
import com.pharmacy.service.StockOutService;
import com.pharmacy.service.StockService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class StockOutServiceImpl extends ServiceImpl<StockOutMapper, StockOut> implements StockOutService {

    @Resource
    private StockOutMapper outMapper;
    @Resource
    private StockService stockService;
    @Resource
    private DrugService drugService;

    @Override
    public IPage<StockOut> pageQuery(long page, long size, String kw, Long storeId, Integer outType) {
        return outMapper.selectOutPage(new Page<>(page, size), kw, storeId, outType);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createOut(StockOut body) {
        Long storeId = body.getStoreId() != null ? body.getStoreId() : UserContext.getStoreId();
        if (storeId == null) {
            throw new BusinessException("请选择出库门店");
        }
        if (body.getDrugId() == null) {
            throw new BusinessException("请选择药品");
        }
        Drug drug = drugService.getById(body.getDrugId());
        if (drug == null) {
            throw new BusinessException("药品不存在");
        }
        int qty = body.getQuantity() == null ? 0 : body.getQuantity();
        if (qty <= 0) {
            throw new BusinessException("出库数量必须大于0");
        }
        deduct(body.getDrugId(), storeId, qty);
        body.setId(null);
        body.setOutNo(genNo("CK"));
        body.setStoreId(storeId);
        body.setOperatorId(UserContext.getUserId());
        return save(body);
    }

    private void deduct(Long drugId, Long storeId, int qty) {
        List<Stock> list = stockService.list(new LambdaQueryWrapper<Stock>()
                .eq(Stock::getDrugId, drugId)
                .eq(Stock::getStoreId, storeId)
                .gt(Stock::getQuantity, 0)
                .orderByAsc(Stock::getExpiryDate));
        int remain = qty;
        for (Stock s : list) {
            if (remain <= 0) {
                break;
            }
            int d = Math.min(s.getQuantity(), remain);
            s.setQuantity(s.getQuantity() - d);
            stockService.updateById(s);
            remain -= d;
        }
        if (remain > 0) {
            throw new BusinessException("库存不足, 当前可用: " + (qty - remain));
        }
    }

    private String genNo(String prefix) {
        return prefix + DateUtil.format(new Date(), "yyyyMMddHHmmss") + RandomUtil.randomNumbers(4);
    }
}
