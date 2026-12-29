package com.pharmacy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pharmacy.entity.SysOperLog;
import com.pharmacy.mapper.SysOperLogMapper;
import com.pharmacy.service.SysOperLogService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class SysOperLogServiceImpl extends ServiceImpl<SysOperLogMapper, SysOperLog> implements SysOperLogService {

    @Override
    public IPage<SysOperLog> pageQuery(long page, long size, String kw) {
        LambdaQueryWrapper<SysOperLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(kw)) {
            wrapper.and(w -> w.like(SysOperLog::getUsername, kw).or().like(SysOperLog::getOperation, kw));
        }
        wrapper.orderByDesc(SysOperLog::getId);
        return page(new Page<>(page, size), wrapper);
    }
}
