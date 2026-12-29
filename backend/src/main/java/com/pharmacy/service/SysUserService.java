package com.pharmacy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pharmacy.entity.SysUser;

public interface SysUserService extends IService<SysUser> {

    IPage<SysUser> pageQuery(long page, long size, String kw, Long roleId, Long storeId);

    boolean addUser(SysUser user);

    boolean updateUser(SysUser user);

    boolean resetPassword(Long id, String password);

    boolean changePassword(String oldPassword, String newPassword);

    SysUser getByUsername(String username);
}
