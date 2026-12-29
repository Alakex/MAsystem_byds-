package com.pharmacy.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pharmacy.common.exception.BusinessException;
import com.pharmacy.common.util.UserContext;
import com.pharmacy.entity.ExpenseRecord;
import com.pharmacy.mapper.ExpenseRecordMapper;
import com.pharmacy.service.ExpenseRecordService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

@Service
public class ExpenseRecordServiceImpl extends ServiceImpl<ExpenseRecordMapper, ExpenseRecord> implements ExpenseRecordService {

    @Resource
    private ExpenseRecordMapper expenseMapper;

    @Override
    public IPage<ExpenseRecord> pageQuery(long page, long size, String kw, Integer status, String expenseType, Long storeId) {
        return expenseMapper.selectExpensePage(new Page<>(page, size), kw, status, expenseType, storeId);
    }

    @Override
    public boolean create(ExpenseRecord body) {
        body.setId(null);
        body.setExpenseNo(genNo("BX"));
        body.setStatus(ExpenseRecord.STATUS_PENDING);
        body.setOperatorId(UserContext.getUserId());
        if (body.getAmount() == null) {
            body.setAmount(BigDecimal.ZERO);
        }
        return save(body);
    }

    @Override
    public boolean approve(Long id) {
        ExpenseRecord e = getById(id);
        if (e == null) {
            throw new BusinessException("报销单不存在");
        }
        if (e.getStatus() != ExpenseRecord.STATUS_PENDING) {
            throw new BusinessException("仅待审批状态可审批");
        }
        e.setStatus(ExpenseRecord.STATUS_APPROVED);
        e.setApproveBy(UserContext.getUserId());
        e.setApproveTime(LocalDateTime.now());
        return updateById(e);
    }

    @Override
    public boolean reject(Long id) {
        ExpenseRecord e = getById(id);
        if (e == null) {
            throw new BusinessException("报销单不存在");
        }
        if (e.getStatus() != ExpenseRecord.STATUS_PENDING) {
            throw new BusinessException("仅待审批状态可驳回");
        }
        e.setStatus(ExpenseRecord.STATUS_REJECTED);
        e.setApproveBy(UserContext.getUserId());
        e.setApproveTime(LocalDateTime.now());
        return updateById(e);
    }

    @Override
    public boolean pay(Long id) {
        ExpenseRecord e = getById(id);
        if (e == null) {
            throw new BusinessException("报销单不存在");
        }
        if (e.getStatus() != ExpenseRecord.STATUS_APPROVED) {
            throw new BusinessException("仅已批准状态可支付");
        }
        e.setStatus(ExpenseRecord.STATUS_PAID);
        return updateById(e);
    }

    @Override
    public BigDecimal sumPaid(Long storeId) {
        BigDecimal v = expenseMapper.sumPaid(storeId);
        return v == null ? BigDecimal.ZERO : v;
    }

    private String genNo(String prefix) {
        return prefix + DateUtil.format(new Date(), "yyyyMMddHHmmss") + RandomUtil.randomNumbers(4);
    }
}
