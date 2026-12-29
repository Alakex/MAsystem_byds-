package com.pharmacy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pharmacy.entity.Menu;
import com.pharmacy.entity.RoleMenu;
import com.pharmacy.mapper.MenuMapper;
import com.pharmacy.service.MenuService;
import com.pharmacy.service.RoleMenuService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class MenuServiceImpl extends ServiceImpl<MenuMapper, Menu> implements MenuService {

    @Resource
    private RoleMenuService roleMenuService;

    @Override
    public List<Menu> listTree() {
        List<Menu> all = list(new LambdaQueryWrapper<Menu>().orderByAsc(Menu::getSort));
        return buildTree(all);
    }

    @Override
    public List<Menu> getMenusByRoleId(Long roleId) {
        List<Long> menuIds = roleMenuService.list(new LambdaQueryWrapper<RoleMenu>().eq(RoleMenu::getRoleId, roleId))
                .stream().map(RoleMenu::getMenuId).collect(Collectors.toList());
        if (menuIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<Menu> menus = list(new LambdaQueryWrapper<Menu>()
                .in(Menu::getId, menuIds)
                .eq(Menu::getVisible, 1)
                .orderByAsc(Menu::getSort));
        return buildTree(menus);
    }

    @Override
    public List<String> getPermsByRoleId(Long roleId) {
        List<Long> menuIds = roleMenuService.list(new LambdaQueryWrapper<RoleMenu>().eq(RoleMenu::getRoleId, roleId))
                .stream().map(RoleMenu::getMenuId).collect(Collectors.toList());
        if (menuIds.isEmpty()) {
            return new ArrayList<>();
        }
        return list(new LambdaQueryWrapper<Menu>().in(Menu::getId, menuIds))
                .stream().map(Menu::getPerms).filter(StringUtils::hasText).collect(Collectors.toList());
    }

    private List<Menu> buildTree(List<Menu> list) {
        Map<Long, List<Menu>> childrenMap = list.stream()
                .collect(Collectors.groupingBy(m -> m.getParentId() == null ? 0L : m.getParentId()));
        for (Menu menu : list) {
            menu.setChildren(childrenMap.get(menu.getId()));
        }
        return list.stream()
                .filter(m -> m.getParentId() == null || m.getParentId() == 0L)
                .collect(Collectors.toList());
    }
}
