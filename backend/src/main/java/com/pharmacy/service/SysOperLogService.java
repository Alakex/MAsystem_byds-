package com.pharmacy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pharmacy.entity.SysOperLog;

public interface SysOperLogService extends IService<SysOperLog> {

    IPage<SysOperLog> pageQuery(long page, long size, String kw);
}
