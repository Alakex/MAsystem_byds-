package com.pharmacy.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pharmacy.entity.Drug;
import com.pharmacy.mapper.DrugMapper;
import com.pharmacy.service.DrugService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;

@Service
public class DrugServiceImpl extends ServiceImpl<DrugMapper, Drug> implements DrugService {

    @Resource
    private DrugMapper drugMapper;

    @Override
    public IPage<Drug> pageQuery(long page, long size, String kw, Long categoryId, Integer status) {
        return drugMapper.selectDrugPage(new Page<>(page, size), kw, categoryId, status);
    }
}
