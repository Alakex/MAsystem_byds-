package com.pharmacy.controller;

import com.pharmacy.common.PageResult;
import com.pharmacy.common.Result;
import com.pharmacy.common.annotation.RequireRole;
import com.pharmacy.dto.AssignMenuDTO;
import com.pharmacy.entity.Role;
import com.pharmacy.service.RoleService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;

/**
 * 角色管理(仅管理员)
 */
@RestController
@RequestMapping("/role")
@RequireRole("admin")
public class RoleController {

    @Resource
    private RoleService roleService;

    @GetMapping("/page")
    public Result<PageResult<Role>> page(@RequestParam(defaultValue = "1") long page,
                                         @RequestParam(defaultValue = "10") long size,
                                         @RequestParam(required = false) String kw) {
        return Result.ok(PageResult.of(roleService.pageQuery(page, size, kw)));
    }

    @GetMapping("/list")
    public Result<List<Role>> list() {
        return Result.ok(roleService.list());
    }

    @PostMapping
    public Result<?> add(@RequestBody Role role) {
        roleService.save(role);
        return Result.ok();
    }

    @PutMapping
    public Result<?> update(@RequestBody Role role) {
        roleService.updateById(role);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        roleService.removeById(id);
        return Result.ok();
    }

    @PutMapping("/assignMenus")
    public Result<?> assignMenus(@RequestBody @Valid AssignMenuDTO dto) {
        roleService.assignMenus(dto.getRoleId(), dto.getMenuIds());
        return Result.ok();
    }

    @GetMapping("/menuIds/{roleId}")
    public Result<List<Long>> menuIds(@PathVariable Long roleId) {
        return Result.ok(roleService.getMenuIds(roleId));
    }
}
