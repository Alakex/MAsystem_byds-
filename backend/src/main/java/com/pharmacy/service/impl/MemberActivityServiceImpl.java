package com.pharmacy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pharmacy.entity.MemberActivity;
import com.pharmacy.mapper.MemberActivityMapper;
import com.pharmacy.service.MemberActivityService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class MemberActivityServiceImpl extends ServiceImpl<MemberActivityMapper, MemberActivity> implements MemberActivityService {

    @Override
    public IPage<MemberActivity> pageQuery(long page, long size, String kw) {
        LambdaQueryWrapper<MemberActivity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(kw)) {
            wrapper.like(MemberActivity::getActivityName, kw);
        }
        wrapper.orderByDesc(MemberActivity::getId);
        return page(new Page<>(page, size), wrapper);
    }
}
