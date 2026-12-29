package com.pharmacy.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pharmacy.entity.SaleOrderItem;
import com.pharmacy.mapper.SaleOrderItemMapper;
import com.pharmacy.service.SaleOrderItemService;
import org.springframework.stereotype.Service;

@Service
public class SaleOrderItemServiceImpl extends ServiceImpl<SaleOrderItemMapper, SaleOrderItem> implements SaleOrderItemService {
}
