package com.pharmacy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pharmacy.entity.MemberActivity;

public interface MemberActivityService extends IService<MemberActivity> {

    IPage<MemberActivity> pageQuery(long page, long size, String kw);
}
