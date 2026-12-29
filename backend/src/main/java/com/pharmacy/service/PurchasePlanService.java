package com.pharmacy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pharmacy.dto.PurchasePlanDTO;
import com.pharmacy.entity.PurchasePlan;

public interface PurchasePlanService extends IService<PurchasePlan> {

    IPage<PurchasePlan> pageQuery(long page, long size, String kw, Integer status, Long storeId);

    boolean createPlan(PurchasePlanDTO dto);

    boolean submit(Long id);

    boolean convert(Long id);

    boolean cancel(Long id);

    PurchasePlan detail(Long id);
}
