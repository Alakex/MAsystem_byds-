package com.pharmacy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pharmacy.dto.SaleReturnDTO;
import com.pharmacy.entity.SaleReturn;

public interface SaleReturnService extends IService<SaleReturn> {

    IPage<SaleReturn> pageQuery(long page, long size, String kw, Long storeId);

    boolean createReturn(SaleReturnDTO dto);

    SaleReturn detail(Long id);
}
