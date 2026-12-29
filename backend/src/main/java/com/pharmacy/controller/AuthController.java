package com.pharmacy.controller;

import cn.hutool.crypto.SecureUtil;
import com.pharmacy.common.Result;
import com.pharmacy.common.exception.BusinessException;
import com.pharmacy.common.model.LoginUser;
import com.pharmacy.common.util.JwtUtil;
import com.pharmacy.common.util.UserContext;
import com.pharmacy.dto.LoginDTO;
import com.pharmacy.dto.PasswordDTO;
import com.pharmacy.entity.Role;
import com.pharmacy.entity.SysUser;
import com.pharmacy.service.MenuService;
import com.pharmacy.service.RoleService;
import com.pharmacy.service.SysUserService;
import com.pharmacy.vo.LoginVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;

/**
 * 认证接口
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Resource
    private SysUserService sysUserService;
    @Resource
    private RoleService roleService;
    @Resource
    private MenuService menuService;
    @Resource
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody @Valid LoginDTO dto) {
        SysUser user = sysUserService.getByUsername(dto.getUsername());
        if (user == null || !SecureUtil.md5(dto.getPassword()).equals(user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException("账号已被禁用");
        }
        Role role = roleService.getById(user.getRoleId());

        LoginUser loginUser = new LoginUser();
        loginUser.setId(user.getId());
        loginUser.setUsername(user.getUsername());
        loginUser.setRealName(user.getRealName());
        loginUser.setRoleId(user.getRoleId());
        loginUser.setRoleKey(role == null ? null : role.getRoleKey());
        loginUser.setStoreId(user.getStoreId());

        LoginVO vo = new LoginVO();
        vo.setToken(jwtUtil.createToken(loginUser));
        vo.setUser(loginUser);
        vo.setMenus(menuService.getMenusByRoleId(user.getRoleId()));
        vo.setPermissions(menuService.getPermsByRoleId(user.getRoleId()));
        return Result.ok("登录成功", vo);
    }

    @GetMapping("/info")
    public Result<LoginUser> info() {
        return Result.ok(UserContext.get());
    }

    @PostMapping("/password")
    public Result<?> password(@RequestBody @Valid PasswordDTO dto) {
        sysUserService.changePassword(dto.getOldPassword(), dto.getNewPassword());
        return Result.ok("密码修改成功", null);
    }
}
