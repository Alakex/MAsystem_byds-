package com.pharmacy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pharmacy.entity.SysConfig;
import com.pharmacy.mapper.SysConfigMapper;
import com.pharmacy.service.SysConfigService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class SysConfigServiceImpl extends ServiceImpl<SysConfigMapper, SysConfig> implements SysConfigService {

    @Override
    public IPage<SysConfig> pageQuery(long page, long size, String kw) {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(kw)) {
            wrapper.and(w -> w.like(SysConfig::getConfigKey, kw).or().like(SysConfig::getConfigName, kw));
        }
        wrapper.orderByAsc(SysConfig::getId);
        return page(new Page<>(page, size), wrapper);
    }
}
