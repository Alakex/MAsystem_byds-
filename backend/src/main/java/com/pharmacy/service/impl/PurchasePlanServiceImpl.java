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
import com.pharmacy.dto.PurchasePlanDTO;
import com.pharmacy.entity.Drug;
import com.pharmacy.entity.PurchasePlan;
import com.pharmacy.entity.PurchasePlanItem;
import com.pharmacy.entity.Store;
import com.pharmacy.entity.Supplier;
import com.pharmacy.entity.SysUser;
import com.pharmacy.mapper.PurchasePlanItemMapper;
import com.pharmacy.mapper.PurchasePlanMapper;
import com.pharmacy.service.DrugService;
import com.pharmacy.service.PurchaseOrderService;
import com.pharmacy.service.PurchasePlanService;
import com.pharmacy.service.StoreService;
import com.pharmacy.service.SupplierService;
import com.pharmacy.service.SysUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class PurchasePlanServiceImpl extends ServiceImpl<PurchasePlanMapper, PurchasePlan> implements PurchasePlanService {

    @Resource
    private PurchasePlanMapper planMapper;
    @Resource
    private PurchasePlanItemMapper planItemMapper;
    @Resource
    private DrugService drugService;
    @Resource
    private SupplierService supplierService;
    @Resource
    private StoreService storeService;
    @Resource
    private SysUserService sysUserService;
    @Resource
    private PurchaseOrderService purchaseOrderService;

    @Override
    public IPage<PurchasePlan> pageQuery(long page, long size, String kw, Integer status, Long storeId) {
        return planMapper.selectPlanPage(new Page<>(page, size), kw, status, storeId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createPlan(PurchasePlanDTO dto) {
        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new BusinessException("请至少添加一条计划明细");
        }
        PurchasePlan plan = new PurchasePlan();
        plan.setPlanNo(genNo("JH"));
        plan.setSupplierId(dto.getSupplierId());
        plan.setStoreId(dto.getStoreId());
        plan.setPlanDate(dto.getPlanDate() == null ? LocalDate.now() : dto.getPlanDate());
        plan.setStatus(PurchasePlan.STATUS_DRAFT);
        plan.setRemark(dto.getRemark());
        plan.setCreateBy(UserContext.getUserId());
        save(plan);
        for (PurchasePlanDTO.Item it : dto.getItems()) {
            PurchasePlanItem pi = new PurchasePlanItem();
            pi.setPlanId(plan.getId());
            pi.setDrugId(it.getDrugId());
            pi.setQuantity(it.getQuantity() == null ? 0 : it.getQuantity());
            pi.setRemark(it.getRemark());
            planItemMapper.insert(pi);
        }
        return true;
    }

    @Override
    public boolean submit(Long id) {
        PurchasePlan plan = getById(id);
        if (plan == null) {
            throw new BusinessException("采购计划不存在");
        }
        if (plan.getStatus() != PurchasePlan.STATUS_DRAFT) {
            throw new BusinessException("仅草稿状态可提交");
        }
        plan.setStatus(PurchasePlan.STATUS_SUBMITTED);
        return updateById(plan);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean convert(Long id) {
        PurchasePlan plan = getById(id);
        if (plan == null) {
            throw new BusinessException("采购计划不存在");
        }
        if (plan.getStatus() != PurchasePlan.STATUS_SUBMITTED) {
            throw new BusinessException("仅已提交状态可转采购单");
        }
        List<PurchasePlanItem> items = planItemMapper.selectList(
                new LambdaQueryWrapper<PurchasePlanItem>().eq(PurchasePlanItem::getPlanId, id));
        if (items.isEmpty()) {
            throw new BusinessException("计划明细为空");
        }
        PurchaseOrderDTO dto = new PurchaseOrderDTO();
        dto.setSupplierId(plan.getSupplierId());
        dto.setStoreId(plan.getStoreId());
        dto.setRemark("由采购计划 " + plan.getPlanNo() + " 生成");
        List<PurchaseOrderDTO.Item> orderItems = new ArrayList<>();
        for (PurchasePlanItem pi : items) {
            PurchaseOrderDTO.Item it = new PurchaseOrderDTO.Item();
            it.setDrugId(pi.getDrugId());
            it.setQuantity(pi.getQuantity());
            orderItems.add(it);
        }
        dto.setItems(orderItems);
        purchaseOrderService.createOrder(dto);
        plan.setStatus(PurchasePlan.STATUS_CONVERTED);
        return updateById(plan);
    }

    @Override
    public boolean cancel(Long id) {
        PurchasePlan plan = getById(id);
        if (plan == null) {
            throw new BusinessException("采购计划不存在");
        }
        if (plan.getStatus() == PurchasePlan.STATUS_CONVERTED) {
            throw new BusinessException("已转采购单的计划不能取消");
        }
        plan.setStatus(PurchasePlan.STATUS_CANCELED);
        return updateById(plan);
    }

    @Override
    public PurchasePlan detail(Long id) {
        PurchasePlan plan = getById(id);
        if (plan == null) {
            throw new BusinessException("采购计划不存在");
        }
        Supplier supplier = supplierService.getById(plan.getSupplierId());
        Store store = storeService.getById(plan.getStoreId());
        SysUser creator = sysUserService.getById(plan.getCreateBy());
        plan.setSupplierName(supplier == null ? null : supplier.getSupplierName());
        plan.setStoreName(store == null ? null : store.getStoreName());
        plan.setCreateByName(creator == null ? null : creator.getRealName());
        List<PurchasePlanItem> items = planItemMapper.selectList(
                new LambdaQueryWrapper<PurchasePlanItem>().eq(PurchasePlanItem::getPlanId, id));
        for (PurchasePlanItem it : items) {
            Drug drug = drugService.getById(it.getDrugId());
            if (drug != null) {
                it.setDrugName(drug.getDrugName());
                it.setSpec(drug.getSpec());
                it.setUnit(drug.getUnit());
            }
        }
        plan.setItems(items);
        return plan;
    }

    private String genNo(String prefix) {
        return prefix + DateUtil.format(new Date(), "yyyyMMddHHmmss") + RandomUtil.randomNumbers(4);
    }
}
