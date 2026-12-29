package com.pharmacy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pharmacy.entity.Menu;

import java.util.List;

public interface MenuService extends IService<Menu> {

    List<Menu> listTree();

    List<Menu> getMenusByRoleId(Long roleId);

    List<String> getPermsByRoleId(Long roleId);
}
