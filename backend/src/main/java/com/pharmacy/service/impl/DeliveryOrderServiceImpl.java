package com.pharmacy.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pharmacy.common.exception.BusinessException;
import com.pharmacy.common.util.DataScope;
import com.pharmacy.common.util.UserContext;
import com.pharmacy.entity.DeliveryOrder;
import com.pharmacy.entity.Drug;
import com.pharmacy.entity.Stock;
import com.pharmacy.entity.StockOut;
import com.pharmacy.mapper.DeliveryOrderMapper;
import com.pharmacy.service.DeliveryOrderService;
import com.pharmacy.service.DeliveryTrackService;
import com.pharmacy.service.DrugService;
import com.pharmacy.service.StockOutService;
import com.pharmacy.service.StockService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Service
public class DeliveryOrderServiceImpl extends ServiceImpl<DeliveryOrderMapper, DeliveryOrder> implements DeliveryOrderService {

    @Resource
    private DeliveryOrderMapper deliveryMapper;
    @Resource
    private StockService stockService;
    @Resource
    private DrugService drugService;
    @Resource
    private StockOutService stockOutService;
    @Resource
    private DeliveryTrackService deliveryTrackService;

    @Override
    public IPage<DeliveryOrder> pageQuery(long page, long size, Integer type, Integer status, String kw, Long storeId) {
        return deliveryMapper.selectDeliveryPage(new Page<>(page, size), type, status, kw, storeId);
    }

    @Override
    public boolean createOrder(DeliveryOrder body) {
        if (body.getFromStoreId() == null || body.getToStoreId() == null) {
            throw new BusinessException("请选择来源门店与目标门店");
        }
        if (body.getFromStoreId().equals(body.getToStoreId())) {
            throw new BusinessException("来源门店与目标门店不能相同");
        }
        if (body.getDrugId() == null) {
            throw new BusinessException("请选择药品");
        }
        if (body.getQuantity() == null || body.getQuantity() <= 0) {
            throw new BusinessException("数量必须大于0");
        }
        body.setId(null);
        body.setOrderNo(genNo(body.getType() != null && body.getType() == DeliveryOrder.TYPE_DELIVERY ? "PS" : "DB"));
        body.setType(body.getType() == null ? DeliveryOrder.TYPE_TRANSFER : body.getType());
        body.setStatus(DeliveryOrder.STATUS_PLAN);
        if (body.getPlanDate() == null) {
            body.setPlanDate(LocalDate.now());
        }
        body.setCreateBy(UserContext.getUserId());
        return save(body);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DeliveryOrder transferOut(DeliveryOrder body) {
        Long fromStoreId = (DataScope.isAdmin() && body.getFromStoreId() != null)
                ? body.getFromStoreId() : DataScope.currentStoreId();
        if (fromStoreId == null) {
            throw new BusinessException("请选择发货仓库");
        }
        if (body.getToStoreId() == null) {
            throw new BusinessException("请选择收货门店");
        }
        if (fromStoreId.equals(body.getToStoreId())) {
            throw new BusinessException("收货门店不能是发货仓库本身");
        }
        body.setId(null);
        body.setFromStoreId(fromStoreId);
        body.setType(DeliveryOrder.TYPE_TRANSFER);
        // 未指定批号时，按近效期先出(FEFO)自动带出发货批次，保证批次可追溯
        if ((body.getBatchNo() == null || body.getBatchNo().isEmpty()) && body.getDrugId() != null) {
            Stock fefo = stockService.getOne(new LambdaQueryWrapper<Stock>()
                    .eq(Stock::getDrugId, body.getDrugId())
                    .eq(Stock::getStoreId, fromStoreId)
                    .gt(Stock::getQuantity, 0)
                    .orderByAsc(Stock::getExpiryDate)
                    .last("limit 1"));
            if (fefo != null) {
                body.setBatchNo(fefo.getBatchNo());
            }
        }
        createOrder(body);
        // 仓库直接发货: 出库并扣减仓库库存
        outbound(body.getId());
        return getById(body.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean outbound(Long id) {
        DeliveryOrder order = getById(id);
        if (order == null) {
            throw new BusinessException("单据不存在");
        }
        if (order.getStatus() != DeliveryOrder.STATUS_PLAN) {
            throw new BusinessException("仅计划状态可出库");
        }
        deduct(order.getDrugId(), order.getFromStoreId(), order.getQuantity(), order.getBatchNo());
        // 记录出库流水
        StockOut out = new StockOut();
        out.setOutNo("CK" + DateUtil.format(new Date(), "yyyyMMddHHmmss") + RandomUtil.randomNumbers(4));
        out.setDrugId(order.getDrugId());
        out.setStoreId(order.getFromStoreId());
        out.setBatchNo(order.getBatchNo());
        out.setQuantity(order.getQuantity());
        out.setOutType(2);
        out.setRefNo(order.getOrderNo());
        out.setOperatorId(UserContext.getUserId());
        out.setRemark(order.getType() == DeliveryOrder.TYPE_DELIVERY ? "配送出库" : "调拨出库");
        stockOutService.save(out);

        order.setStatus(DeliveryOrder.STATUS_OUT);
        order.setOutTime(LocalDateTime.now());
        updateById(order);
        deliveryTrackService.add(order.getId(), 1,
                order.getType() == DeliveryOrder.TYPE_DELIVERY ? "发货门店" : "来源门店", "已出库，等待配送");
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean receive(Long id) {
        DeliveryOrder order = getById(id);
        if (order == null) {
            throw new BusinessException("单据不存在");
        }
        if (order.getStatus() != DeliveryOrder.STATUS_OUT) {
            throw new BusinessException("仅已出库状态可收货");
        }
        addStock(order);
        order.setStatus(DeliveryOrder.STATUS_RECEIVED);
        order.setReceiveTime(LocalDateTime.now());
        updateById(order);
        deliveryTrackService.add(order.getId(), 4, "收货门店", "已收货，配送完成");
        return true;
    }

    @Override
    public boolean cancel(Long id) {
        DeliveryOrder order = getById(id);
        if (order == null) {
            throw new BusinessException("单据不存在");
        }
        if (order.getStatus() != DeliveryOrder.STATUS_PLAN) {
            throw new BusinessException("已出库的单据不能取消");
        }
        order.setStatus(DeliveryOrder.STATUS_CANCELED);
        return updateById(order);
    }

    @Override
    public DeliveryOrder detail(Long id) {
        return getById(id);
    }

    private void deduct(Long drugId, Long storeId, int qty, String batchNo) {
        LambdaQueryWrapper<Stock> qw = new LambdaQueryWrapper<Stock>()
                .eq(Stock::getDrugId, drugId)
                .eq(Stock::getStoreId, storeId)
                .gt(Stock::getQuantity, 0);
        if (batchNo != null && !batchNo.isEmpty()) {
            // 指定批号时只扣该批次，避免账面批号与实际扣减批次不一致
            qw.eq(Stock::getBatchNo, batchNo);
        }
        qw.orderByAsc(Stock::getExpiryDate);
        List<Stock> list = stockService.list(qw);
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
            throw new BusinessException("来源门店库存不足");
        }
    }

    private void addStock(DeliveryOrder order) {
        Drug drug = drugService.getById(order.getDrugId());
        String batchNo = order.getBatchNo();
        if (batchNo == null || batchNo.isEmpty()) {
            batchNo = "B" + DateUtil.format(new Date(), "yyyyMMdd") + RandomUtil.randomNumbers(4);
            order.setBatchNo(batchNo);
        }
        Stock exist = stockService.getOne(new LambdaQueryWrapper<Stock>()
                .eq(Stock::getDrugId, order.getDrugId())
                .eq(Stock::getStoreId, order.getToStoreId())
                .eq(Stock::getBatchNo, batchNo)
                .last("limit 1"));
        if (exist != null) {
            exist.setQuantity(exist.getQuantity() + order.getQuantity());
            stockService.updateById(exist);
            return;
        }
        Stock target = new Stock();
        target.setDrugId(order.getDrugId());
        target.setStoreId(order.getToStoreId());
        target.setBatchNo(batchNo);
        target.setQuantity(order.getQuantity());
        target.setWarningQuantity(10);
        // 复制来源批次效期
        Stock src = stockService.getOne(new LambdaQueryWrapper<Stock>()
                .eq(Stock::getDrugId, order.getDrugId())
                .eq(Stock::getStoreId, order.getFromStoreId())
                .eq(Stock::getBatchNo, batchNo)
                .last("limit 1"));
        if (src != null && src.getExpiryDate() != null) {
            target.setProductionDate(src.getProductionDate());
            target.setExpiryDate(src.getExpiryDate());
        } else {
            LocalDate now = LocalDate.now();
            target.setProductionDate(now);
            int shelf = (drug != null && drug.getShelfLife() != null) ? drug.getShelfLife() : 24;
            target.setExpiryDate(now.plusMonths(shelf));
        }
        stockService.save(target);
    }

    private String genNo(String prefix) {
        return prefix + DateUtil.format(new Date(), "yyyyMMddHHmmss") + RandomUtil.randomNumbers(4);
    }
}
