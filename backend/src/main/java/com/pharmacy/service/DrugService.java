package com.pharmacy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pharmacy.entity.Drug;

public interface DrugService extends IService<Drug> {

    IPage<Drug> pageQuery(long page, long size, String kw, Long categoryId, Integer status);
}
