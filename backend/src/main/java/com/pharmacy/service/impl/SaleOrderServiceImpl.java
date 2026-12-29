package com.pharmacy.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pharmacy.common.exception.BusinessException;
import com.pharmacy.common.util.UserContext;
import com.pharmacy.dto.SaleOrderDTO;
import com.pharmacy.entity.Drug;
import com.pharmacy.entity.Member;
import com.pharmacy.entity.MemberPointsLog;
import com.pharmacy.entity.SaleOrder;
import com.pharmacy.entity.SaleOrderItem;
import com.pharmacy.entity.Stock;
import com.pharmacy.entity.Store;
import com.pharmacy.entity.SysUser;
import com.pharmacy.mapper.SaleOrderMapper;
import com.pharmacy.service.DrugService;
import com.pharmacy.service.MemberPointsLogService;
import com.pharmacy.service.MemberService;
import com.pharmacy.service.SaleOrderItemService;
import com.pharmacy.service.SaleOrderService;
import com.pharmacy.service.StockService;
import com.pharmacy.service.StoreService;
import com.pharmacy.service.SysUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class SaleOrderServiceImpl extends ServiceImpl<SaleOrderMapper, SaleOrder> implements SaleOrderService {

    @Resource
    private SaleOrderMapper saleOrderMapper;
    @Resource
    private SaleOrderItemService saleOrderItemService;
    @Resource
    private DrugService drugService;
    @Resource
    private StockService stockService;
    @Resource
    private MemberService memberService;
    @Resource
    private MemberPointsLogService memberPointsLogService;
    @Resource
    private StoreService storeService;
    @Resource
    private SysUserService sysUserService;

    @Override
    public IPage<SaleOrder> pageQuery(long page, long size, String kw, Long storeId, String startDate, String endDate) {
        return saleOrderMapper.selectSalePage(new Page<>(page, size), kw, storeId, startDate, endDate);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createSale(SaleOrderDTO dto) {
        Long storeId = dto.getStoreId() != null ? dto.getStoreId() : UserContext.getStoreId();
        if (storeId == null) {
            throw new BusinessException("请选择销售门店");
        }

        SaleOrder order = new SaleOrder();
        order.setOrderNo(genNo("XS"));
        order.setStoreId(storeId);
        order.setMemberId(dto.getMemberId());
        order.setPaymentMethod(dto.getPaymentMethod());
        order.setOperatorId(UserContext.getUserId());

        BigDecimal total = BigDecimal.ZERO;
        List<SaleOrderItem> items = new ArrayList<>();
        for (SaleOrderDTO.Item it : dto.getItems()) {
            Drug drug = drugService.getById(it.getDrugId());
            if (drug == null) {
                throw new BusinessException("药品不存在");
            }
            int available = getAvailableStock(it.getDrugId(), storeId);
            if (available < it.getQuantity()) {
                throw new BusinessException("药品[" + drug.getDrugName() + "]库存不足,当前可用:" + available);
            }
            SaleOrderItem soi = new SaleOrderItem();
            soi.setDrugId(it.getDrugId());
            soi.setQuantity(it.getQuantity());
            soi.setSalePrice(drug.getSalePrice());
            soi.setAmount(drug.getSalePrice().multiply(BigDecimal.valueOf(it.getQuantity())));
            items.add(soi);
            total = total.add(soi.getAmount());
        }
        order.setTotalAmount(total);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setPayAmount(total);
        save(order);

        for (SaleOrderItem soi : items) {
            soi.setOrderId(order.getId());
            saleOrderItemService.save(soi);
            deductStock(soi.getDrugId(), storeId, soi.getQuantity());
        }

        // 会员积分与累计消费
        if (dto.getMemberId() != null) {
            Member member = memberService.getById(dto.getMemberId());
            if (member != null) {
                int points = total.intValue();
                int oldPoints = member.getPoints() == null ? 0 : member.getPoints();
                BigDecimal oldConsumption = member.getTotalConsumption() == null ? BigDecimal.ZERO : member.getTotalConsumption();
                member.setPoints(oldPoints + points);
                member.setTotalConsumption(oldConsumption.add(total));
                memberService.updateById(member);

                MemberPointsLog log = new MemberPointsLog();
                log.setMemberId(member.getId());
                log.setChangePoints(points);
                log.setType(0);
                log.setDescription("消费" + total + "元获得积分");
                memberPointsLogService.save(log);
            }
        }
        return true;
    }

    @Override
    public List<Map<String, Object>> exportDetail(String kw, Long storeId, String startDate, String endDate) {
        return saleOrderMapper.selectSaleDetail(kw, storeId, startDate, endDate);
    }

    @Override
    public SaleOrder getDetail(Long id) {
        SaleOrder order = getById(id);
        if (order == null) {
            throw new BusinessException("销售单不存在");
        }
        Store store = storeService.getById(order.getStoreId());
        SysUser operator = sysUserService.getById(order.getOperatorId());
        Member member = order.getMemberId() == null ? null : memberService.getById(order.getMemberId());
        order.setStoreName(store == null ? null : store.getStoreName());
        order.setOperatorName(operator == null ? null : operator.getRealName());
        order.setMemberName(member == null ? null : member.getName());

        List<SaleOrderItem> items = saleOrderItemService.list(
                new LambdaQueryWrapper<SaleOrderItem>().eq(SaleOrderItem::getOrderId, id));
        for (SaleOrderItem item : items) {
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

    private int getAvailableStock(Long drugId, Long storeId) {
        List<Stock> stocks = stockService.list(new LambdaQueryWrapper<Stock>()
                .eq(Stock::getDrugId, drugId)
                .eq(Stock::getStoreId, storeId));
        return stocks.stream().mapToInt(s -> s.getQuantity() == null ? 0 : s.getQuantity()).sum();
    }

    private void deductStock(Long drugId, Long storeId, int quantity) {
        List<Stock> stocks = stockService.list(new LambdaQueryWrapper<Stock>()
                .eq(Stock::getDrugId, drugId)
                .eq(Stock::getStoreId, storeId)
                .gt(Stock::getQuantity, 0)
                .orderByAsc(Stock::getExpiryDate));
        int remaining = quantity;
        for (Stock stock : stocks) {
            if (remaining <= 0) {
                break;
            }
            int cur = stock.getQuantity();
            int deduct = Math.min(cur, remaining);
            stock.setQuantity(cur - deduct);
            stockService.updateById(stock);
            remaining -= deduct;
        }
        if (remaining > 0) {
            throw new BusinessException("库存不足");
        }
    }

    private String genNo(String prefix) {
        return prefix + DateUtil.format(new Date(), "yyyyMMddHHmmss") + RandomUtil.randomNumbers(4);
    }
}
