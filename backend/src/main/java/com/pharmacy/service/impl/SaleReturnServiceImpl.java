package com.pharmacy.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pharmacy.common.exception.BusinessException;
import com.pharmacy.common.util.UserContext;
import com.pharmacy.dto.SaleReturnDTO;
import com.pharmacy.entity.Drug;
import com.pharmacy.entity.Member;
import com.pharmacy.entity.MemberPointsLog;
import com.pharmacy.entity.SaleOrder;
import com.pharmacy.entity.SaleOrderItem;
import com.pharmacy.entity.SaleReturn;
import com.pharmacy.entity.SaleReturnItem;
import com.pharmacy.entity.Stock;
import com.pharmacy.entity.Store;
import com.pharmacy.entity.SysUser;
import com.pharmacy.mapper.SaleReturnItemMapper;
import com.pharmacy.mapper.SaleReturnMapper;
import com.pharmacy.service.DrugService;
import com.pharmacy.service.MemberPointsLogService;
import com.pharmacy.service.MemberService;
import com.pharmacy.service.SaleOrderItemService;
import com.pharmacy.service.SaleOrderService;
import com.pharmacy.service.SaleReturnService;
import com.pharmacy.service.StockService;
import com.pharmacy.service.StoreService;
import com.pharmacy.service.SysUserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class SaleReturnServiceImpl extends ServiceImpl<SaleReturnMapper, SaleReturn> implements SaleReturnService {

    @Resource
    private SaleReturnMapper returnMapper;
    @Resource
    private SaleReturnItemMapper returnItemMapper;
    @Resource
    private SaleOrderService saleOrderService;
    @Resource
    private SaleOrderItemService saleOrderItemService;
    @Resource
    private StockService stockService;
    @Resource
    private MemberService memberService;
    @Resource
    private MemberPointsLogService memberPointsLogService;
    @Resource
    private DrugService drugService;
    @Resource
    private StoreService storeService;
    @Resource
    private SysUserService sysUserService;

    @Override
    public IPage<SaleReturn> pageQuery(long page, long size, String kw, Long storeId) {
        return returnMapper.selectReturnPage(new Page<>(page, size), kw, storeId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createReturn(SaleReturnDTO dto) {
        if (dto.getOrderId() == null) {
            throw new BusinessException("请选择销售单");
        }
        SaleOrder order = saleOrderService.getById(dto.getOrderId());
        if (order == null) {
            throw new BusinessException("销售单不存在");
        }
        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new BusinessException("请选择退货药品");
        }

        BigDecimal total = BigDecimal.ZERO;
        List<SaleReturnItem> items = new ArrayList<>();
        for (SaleReturnDTO.Item it : dto.getItems()) {
            if (it.getQuantity() == null || it.getQuantity() <= 0) {
                continue;
            }
            SaleOrderItem soi = saleOrderItemService.getOne(new LambdaQueryWrapper<SaleOrderItem>()
                    .eq(SaleOrderItem::getOrderId, order.getId())
                    .eq(SaleOrderItem::getDrugId, it.getDrugId())
                    .last("limit 1"));
            if (soi == null) {
                throw new BusinessException("该销售单中不存在所选药品");
            }
            int returned = returnItemMapper.sumReturned(order.getId(), it.getDrugId());
            int canReturn = soi.getQuantity() - returned;
            if (it.getQuantity() > canReturn) {
                throw new BusinessException("退货数量超过可退数量, 该药品最多可退 " + canReturn);
            }
            BigDecimal price = it.getSalePrice() != null ? it.getSalePrice() : soi.getSalePrice();
            SaleReturnItem ri = new SaleReturnItem();
            ri.setDrugId(it.getDrugId());
            ri.setQuantity(it.getQuantity());
            ri.setSalePrice(price);
            ri.setAmount(price.multiply(BigDecimal.valueOf(it.getQuantity())));
            items.add(ri);
            total = total.add(ri.getAmount());
        }
        if (items.isEmpty()) {
            throw new BusinessException("请填写有效的退货数量");
        }

        SaleReturn ret = new SaleReturn();
        ret.setReturnNo(genNo("TH"));
        ret.setOrderId(order.getId());
        ret.setOrderNo(order.getOrderNo());
        ret.setStoreId(order.getStoreId());
        ret.setMemberId(order.getMemberId());
        ret.setTotalAmount(total);
        ret.setReason(dto.getReason());
        ret.setOperatorId(UserContext.getUserId());
        save(ret);

        for (SaleReturnItem ri : items) {
            ri.setReturnId(ret.getId());
            returnItemMapper.insert(ri);
            restoreStock(ri, order.getStoreId());
        }
        deductMemberPoints(order.getMemberId(), total);
        return true;
    }

    @Override
    public SaleReturn detail(Long id) {
        SaleReturn ret = getById(id);
        if (ret == null) {
            throw new BusinessException("退货单不存在");
        }
        Store store = storeService.getById(ret.getStoreId());
        SysUser operator = sysUserService.getById(ret.getOperatorId());
        Member member = ret.getMemberId() == null ? null : memberService.getById(ret.getMemberId());
        ret.setStoreName(store == null ? null : store.getStoreName());
        ret.setOperatorName(operator == null ? null : operator.getRealName());
        ret.setMemberName(member == null ? null : member.getName());
        List<SaleReturnItem> items = returnItemMapper.selectList(
                new LambdaQueryWrapper<SaleReturnItem>().eq(SaleReturnItem::getReturnId, id));
        for (SaleReturnItem it : items) {
            Drug drug = drugService.getById(it.getDrugId());
            if (drug != null) {
                it.setDrugName(drug.getDrugName());
                it.setSpec(drug.getSpec());
                it.setUnit(drug.getUnit());
            }
        }
        ret.setItems(items);
        return ret;
    }

    /** 退货回补库存: 优先加到该门店该药品最早效期的批次 */
    private void restoreStock(SaleReturnItem ri, Long storeId) {
        Stock s = stockService.getOne(new LambdaQueryWrapper<Stock>()
                .eq(Stock::getDrugId, ri.getDrugId())
                .eq(Stock::getStoreId, storeId)
                .orderByAsc(Stock::getExpiryDate)
                .last("limit 1"));
        if (s != null) {
            s.setQuantity((s.getQuantity() == null ? 0 : s.getQuantity()) + ri.getQuantity());
            stockService.updateById(s);
            return;
        }
        Drug drug = drugService.getById(ri.getDrugId());
        LocalDate now = LocalDate.now();
        int shelf = (drug != null && drug.getShelfLife() != null) ? drug.getShelfLife() : 24;
        Stock ns = new Stock();
        ns.setDrugId(ri.getDrugId());
        ns.setStoreId(storeId);
        ns.setBatchNo("TH" + DateUtil.format(new Date(), "yyyyMMdd") + RandomUtil.randomNumbers(4));
        ns.setQuantity(ri.getQuantity());
        ns.setWarningQuantity(10);
        ns.setProductionDate(now);
        ns.setExpiryDate(now.plusMonths(shelf));
        stockService.save(ns);
    }

    /** 退货扣减会员积分与累计消费 */
    private void deductMemberPoints(Long memberId, BigDecimal amount) {
        if (memberId == null) {
            return;
        }
        Member member = memberService.getById(memberId);
        if (member == null) {
            return;
        }
        int points = amount.intValue();
        int oldPoints = member.getPoints() == null ? 0 : member.getPoints();
        BigDecimal oldConsumption = member.getTotalConsumption() == null ? BigDecimal.ZERO : member.getTotalConsumption();
        member.setPoints(Math.max(0, oldPoints - points));
        member.setTotalConsumption(oldConsumption.subtract(amount).max(BigDecimal.ZERO));
        memberService.updateById(member);

        MemberPointsLog log = new MemberPointsLog();
        log.setMemberId(memberId);
        log.setChangePoints(-points);
        log.setType(1);
        log.setDescription("销售退货扣减积分");
        memberPointsLogService.save(log);
    }

    private String genNo(String prefix) {
        return prefix + DateUtil.format(new Date(), "yyyyMMddHHmmss") + RandomUtil.randomNumbers(4);
    }
}
