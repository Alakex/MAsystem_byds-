package com.pharmacy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pharmacy.entity.ExpenseRecord;

import java.math.BigDecimal;

public interface ExpenseRecordService extends IService<ExpenseRecord> {

    IPage<ExpenseRecord> pageQuery(long page, long size, String kw, Integer status, String expenseType, Long storeId);

    boolean create(ExpenseRecord body);

    boolean approve(Long id);

    boolean reject(Long id);

    boolean pay(Long id);

    BigDecimal sumPaid(Long storeId);
}
