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
import com.pharmacy.entity.StockCheck;
import com.pharmacy.entity.StockCheckItem;
import com.pharmacy.entity.Store;
import com.pharmacy.entity.SysUser;
import com.pharmacy.mapper.StockCheckItemMapper;
import com.pharmacy.mapper.StockCheckMapper;
import com.pharmacy.service.DrugService;
import com.pharmacy.service.StockCheckService;
import com.pharmacy.service.StockService;
import com.pharmacy.service.StoreService;
import com.pharmacy.service.SysUserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Service
public class StockCheckServiceImpl extends ServiceImpl<StockCheckMapper, StockCheck> implements StockCheckService {

    @Resource
    private StockCheckMapper checkMapper;
    @Resource
    private StockCheckItemMapper itemMapper;
    @Resource
    private StockService stockService;
    @Resource
    private StoreService storeService;
    @Resource
    private SysUserService sysUserService;
    @Resource
    private DrugService drugService;

    @Override
    public IPage<StockCheck> pageQuery(long page, long size, String kw, Long storeId, Integer status) {
        return checkMapper.selectCheckPage(new Page<>(page, size), kw, storeId, status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createCheck(Long storeId, String remark) {
        if (storeId == null) {
            throw new BusinessException("请选择盘点门店");
        }
        StockCheck check = new StockCheck();
        check.setCheckNo(genNo("PD"));
        check.setStoreId(storeId);
        check.setCheckDate(LocalDate.now());
        check.setStatus(StockCheck.STATUS_CHECKING);
        check.setRemark(remark);
        check.setCreateBy(UserContext.getUserId());
        save(check);

        List<Stock> stocks = stockService.list(new LambdaQueryWrapper<Stock>()
                .eq(Stock::getStoreId, storeId)
                .gt(Stock::getQuantity, 0));
        for (Stock s : stocks) {
            StockCheckItem item = new StockCheckItem();
            item.setCheckId(check.getId());
            item.setStockId(s.getId());
            item.setDrugId(s.getDrugId());
            item.setBatchNo(s.getBatchNo());
            item.setSystemQty(s.getQuantity());
            item.setActualQty(s.getQuantity());
            item.setDiffQty(0);
            itemMapper.insert(item);
        }
        return true;
    }

    @Override
    public boolean updateItems(Long checkId, List<StockCheckItem> items) {
        StockCheck check = getById(checkId);
        if (check == null) {
            throw new BusinessException("盘点单不存在");
        }
        if (check.getStatus() != StockCheck.STATUS_CHECKING) {
            throw new BusinessException("仅盘点中的单据可录入实盘数量");
        }
        if (items == null) {
            return true;
        }
        for (StockCheckItem it : items) {
            if (it.getId() == null) {
                continue;
            }
            StockCheckItem db = itemMapper.selectById(it.getId());
            if (db == null || !db.getCheckId().equals(checkId)) {
                continue;
            }
            int actual = it.getActualQty() == null ? 0 : it.getActualQty();
            db.setActualQty(actual);
            db.setDiffQty(actual - (db.getSystemQty() == null ? 0 : db.getSystemQty()));
            db.setRemark(it.getRemark());
            itemMapper.updateById(db);
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean confirm(Long id) {
        StockCheck check = getById(id);
        if (check == null) {
            throw new BusinessException("盘点单不存在");
        }
        if (check.getStatus() != StockCheck.STATUS_CHECKING) {
            throw new BusinessException("仅盘点中的单据可确认");
        }
        List<StockCheckItem> items = itemMapper.selectList(
                new LambdaQueryWrapper<StockCheckItem>().eq(StockCheckItem::getCheckId, id));
        for (StockCheckItem it : items) {
            if (it.getStockId() == null) {
                continue;
            }
            Stock s = stockService.getById(it.getStockId());
            if (s != null) {
                s.setQuantity(it.getActualQty() == null ? 0 : it.getActualQty());
                stockService.updateById(s);
            }
        }
        check.setStatus(StockCheck.STATUS_CONFIRMED);
        check.setConfirmTime(LocalDateTime.now());
        return updateById(check);
    }

    @Override
    public boolean cancel(Long id) {
        StockCheck check = getById(id);
        if (check == null) {
            throw new BusinessException("盘点单不存在");
        }
        if (check.getStatus() != StockCheck.STATUS_CHECKING) {
            throw new BusinessException("仅盘点中的单据可取消");
        }
        check.setStatus(StockCheck.STATUS_CANCELED);
        return updateById(check);
    }

    @Override
    public StockCheck detail(Long id) {
        StockCheck check = getById(id);
        if (check == null) {
            throw new BusinessException("盘点单不存在");
        }
        Store store = storeService.getById(check.getStoreId());
        SysUser creator = sysUserService.getById(check.getCreateBy());
        check.setStoreName(store == null ? null : store.getStoreName());
        check.setCreateByName(creator == null ? null : creator.getRealName());
        List<StockCheckItem> items = itemMapper.selectList(
                new LambdaQueryWrapper<StockCheckItem>().eq(StockCheckItem::getCheckId, id));
        for (StockCheckItem it : items) {
            Drug drug = drugService.getById(it.getDrugId());
            if (drug != null) {
                it.setDrugName(drug.getDrugName());
                it.setSpec(drug.getSpec());
                it.setUnit(drug.getUnit());
            }
        }
        check.setItems(items);
        return check;
    }

    private String genNo(String prefix) {
        return prefix + DateUtil.format(new Date(), "yyyyMMddHHmmss") + RandomUtil.randomNumbers(4);
    }
}
