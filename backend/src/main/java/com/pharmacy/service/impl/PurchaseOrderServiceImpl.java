package com.pharmacy.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pharmacy.common.exception.BusinessException;
import com.pharmacy.common.util.UserContext;
import com.pharmacy.dto.PurchaseOrderDTO;
import com.pharmacy.entity.Drug;
import com.pharmacy.entity.PurchaseOrder;
import com.pharmacy.entity.PurchaseOrderItem;
import com.pharmacy.entity.Stock;
import com.pharmacy.entity.StockIn;
import com.pharmacy.entity.Store;
import com.pharmacy.entity.Supplier;
import com.pharmacy.entity.SysUser;
import com.pharmacy.mapper.PurchaseOrderMapper;
import com.pharmacy.service.DrugService;
import com.pharmacy.service.PurchaseOrderItemService;
import com.pharmacy.service.PurchaseOrderService;
import com.pharmacy.service.StockInService;
import com.pharmacy.service.StockService;
import com.pharmacy.service.StoreService;
import com.pharmacy.service.SupplierService;
import com.pharmacy.service.SysUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class PurchaseOrderServiceImpl extends ServiceImpl<PurchaseOrderMapper, PurchaseOrder> implements PurchaseOrderService {

    @Resource
    private PurchaseOrderMapper purchaseOrderMapper;
    @Resource
    private PurchaseOrderItemService purchaseOrderItemService;
    @Resource
    private DrugService drugService;
    @Resource
    private StockService stockService;
    @Resource
    private StockInService stockInService;
    @Resource
    private SupplierService supplierService;
    @Resource
    private StoreService storeService;
    @Resource
    private SysUserService sysUserService;

    @Override
    public IPage<PurchaseOrder> pageQuery(long page, long size, String kw, Integer status, Long storeId) {
        return purchaseOrderMapper.selectPurchasePage(new Page<>(page, size), kw, status, storeId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createOrder(PurchaseOrderDTO dto) {
        PurchaseOrder order = new PurchaseOrder();
        order.setOrderNo(genNo("CG"));
        order.setSupplierId(dto.getSupplierId());
        order.setStoreId(dto.getStoreId());
        order.setStatus(0);
        order.setRemark(dto.getRemark());
        order.setCreateBy(UserContext.getUserId());

        BigDecimal total = BigDecimal.ZERO;
        List<PurchaseOrderItem> items = new ArrayList<>();
        for (PurchaseOrderDTO.Item it : dto.getItems()) {
            Drug drug = drugService.getById(it.getDrugId());
            if (drug == null) {
                throw new BusinessException("药品不存在");
            }
            PurchaseOrderItem poi = new PurchaseOrderItem();
            poi.setDrugId(it.getDrugId());
            poi.setQuantity(it.getQuantity());
            BigDecimal price = it.getPurchasePrice() != null ? it.getPurchasePrice() : drug.getPurchasePrice();
            poi.setPurchasePrice(price);
            poi.setAmount(price.multiply(BigDecimal.valueOf(it.getQuantity())));
            items.add(poi);
            total = total.add(poi.getAmount());
        }
        order.setTotalAmount(total);
        save(order);
        for (PurchaseOrderItem poi : items) {
            poi.setOrderId(order.getId());
            purchaseOrderItemService.save(poi);
        }
        return true;
    }

    @Override
    public boolean audit(Long id) {
        PurchaseOrder order = getById(id);
        if (order == null) {
            throw new BusinessException("采购单不存在");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException("仅待审核状态可审核");
        }
        order.setStatus(1);
        return updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean confirm(Long id) {
        PurchaseOrder order = getById(id);
        if (order == null) {
            throw new BusinessException("采购单不存在");
        }
        if (order.getStatus() != 1) {
            throw new BusinessException("仅已审核状态可入库");
        }
        List<PurchaseOrderItem> items = purchaseOrderItemService.list(
                new LambdaQueryWrapper<PurchaseOrderItem>().eq(PurchaseOrderItem::getOrderId, id));
        for (PurchaseOrderItem item : items) {
            Drug drug = drugService.getById(item.getDrugId());
            String batchNo = "B" + DateUtil.format(new Date(), "yyyyMMdd") + RandomUtil.randomNumbers(4);
            LocalDate productionDate = LocalDate.now();
            int shelfLife = drug.getShelfLife() == null ? 24 : drug.getShelfLife();
            LocalDate expiryDate = productionDate.plusMonths(shelfLife);

            Stock stock = new Stock();
            stock.setDrugId(item.getDrugId());
            stock.setStoreId(order.getStoreId());
            stock.setBatchNo(batchNo);
            stock.setQuantity(item.getQuantity());
            stock.setWarningQuantity(10);
            stock.setProductionDate(productionDate);
            stock.setExpiryDate(expiryDate);
            stockService.save(stock);

            StockIn si = new StockIn();
            si.setInNo(genNo("RK"));
            si.setDrugId(item.getDrugId());
            si.setStoreId(order.getStoreId());
            si.setBatchNo(batchNo);
            si.setQuantity(item.getQuantity());
            si.setPurchasePrice(item.getPurchasePrice());
            si.setProductionDate(productionDate);
            si.setExpiryDate(expiryDate);
            si.setOperatorId(UserContext.getUserId());
            stockInService.save(si);
        }
        order.setStatus(2);
        return updateById(order);
    }

    @Override
    public boolean cancel(Long id) {
        PurchaseOrder order = getById(id);
        if (order == null) {
            throw new BusinessException("采购单不存在");
        }
        if (order.getStatus() == 2) {
            throw new BusinessException("已入库的采购单不能取消");
        }
        order.setStatus(3);
        return updateById(order);
    }

    @Override
    public PurchaseOrder getDetail(Long id) {
        PurchaseOrder order = getById(id);
        if (order == null) {
            throw new BusinessException("采购单不存在");
        }
        Supplier supplier = supplierService.getById(order.getSupplierId());
        Store store = storeService.getById(order.getStoreId());
        SysUser creator = sysUserService.getById(order.getCreateBy());
        order.setSupplierName(supplier == null ? null : supplier.getSupplierName());
        order.setStoreName(store == null ? null : store.getStoreName());
        order.setCreateByName(creator == null ? null : creator.getRealName());

        List<PurchaseOrderItem> items = purchaseOrderItemService.list(
                new LambdaQueryWrapper<PurchaseOrderItem>().eq(PurchaseOrderItem::getOrderId, id));
        for (PurchaseOrderItem item : items) {
            Drug drug = drugService.getById(item.getDrugId());
            if (drug != null) {
                item.setDrugName(drug.getDrugName());
                item.setSpec(drug.getSpec());
                item.setUnit(drug.getUnit());
            }
        }
        order.setItems(items);
        return order;
    }

    private String genNo(String prefix) {
        return prefix + DateUtil.format(new Date(), "yyyyMMddHHmmss") + RandomUtil.randomNumbers(4);
    }
}
