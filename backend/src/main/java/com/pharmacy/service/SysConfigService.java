package com.pharmacy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pharmacy.entity.SysConfig;

public interface SysConfigService extends IService<SysConfig> {

    IPage<SysConfig> pageQuery(long page, long size, String kw);
}
