package com.pharmacy.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pharmacy.common.util.UserContext;
import com.pharmacy.entity.PaymentRecord;
import com.pharmacy.mapper.PaymentRecordMapper;
import com.pharmacy.service.ExpenseRecordService;
import com.pharmacy.service.PaymentRecordService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PaymentRecordServiceImpl extends ServiceImpl<PaymentRecordMapper, PaymentRecord> implements PaymentRecordService {

    @Resource
    private PaymentRecordMapper paymentMapper;
    @Resource
    private ExpenseRecordService expenseRecordService;

    @Override
    public IPage<PaymentRecord> pageQuery(long page, long size, Integer type, Integer bizType, String kw, Long storeId) {
        return paymentMapper.selectPaymentPage(new Page<>(page, size), type, bizType, kw, storeId);
    }

    @Override
    public boolean createPayment(PaymentRecord body) {
        if (body.getAmount() == null) {
            body.setAmount(java.math.BigDecimal.ZERO);
        }
        if (body.getType() == null) {
            body.setType(PaymentRecord.TYPE_RECEIVE);
        }
        body.setId(null);
        body.setPaymentNo(genNo(body.getType() == PaymentRecord.TYPE_PAY ? "FK" : "SK"));
        body.setStatus(1);
        body.setOperatorId(UserContext.getUserId());
        return save(body);
    }

    @Override
    public List<Map<String, Object>> reconcile(Long storeId) {
        return paymentMapper.reconcileSale(storeId);
    }

    @Override
    public Map<String, Object> report(Long storeId) {
        Map<String, Object> map = new HashMap<>();
        map.put("total", paymentMapper.totalReport(storeId));
        map.put("monthly", paymentMapper.monthlyReport(storeId));
        map.put("reimburse", expenseRecordService.sumPaid(storeId));
        return map;
    }

    private String genNo(String prefix) {
        return prefix + DateUtil.format(new Date(), "yyyyMMddHHmmss") + RandomUtil.randomNumbers(4);
    }
}
