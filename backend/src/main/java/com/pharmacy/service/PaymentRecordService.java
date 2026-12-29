package com.pharmacy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pharmacy.entity.PaymentRecord;

import java.util.List;
import java.util.Map;

public interface PaymentRecordService extends IService<PaymentRecord> {

    IPage<PaymentRecord> pageQuery(long page, long size, Integer type, Integer bizType, String kw, Long storeId);

    boolean createPayment(PaymentRecord body);

    List<Map<String, Object>> reconcile(Long storeId);

    Map<String, Object> report(Long storeId);
}
