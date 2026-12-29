package com.pharmacy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pharmacy.entity.Role;

import java.util.List;

public interface RoleService extends IService<Role> {

    IPage<Role> pageQuery(long page, long size, String kw);

    boolean assignMenus(Long roleId, List<Long> menuIds);

    List<Long> getMenuIds(Long roleId);
}
