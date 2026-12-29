package com.pharmacy.service.impl;

import cn.hutool.crypto.SecureUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pharmacy.common.exception.BusinessException;
import com.pharmacy.common.util.UserContext;
import com.pharmacy.entity.SysUser;
import com.pharmacy.mapper.SysUserMapper;
import com.pharmacy.service.SysUserService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;

@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    @Resource
    private SysUserMapper sysUserMapper;

    @Override
    public IPage<SysUser> pageQuery(long page, long size, String kw, Long roleId, Long storeId) {
        return sysUserMapper.selectUserPage(new Page<>(page, size), kw, roleId, storeId);
    }

    @Override
    public boolean addUser(SysUser user) {
        if (getByUsername(user.getUsername()) != null) {
            throw new BusinessException("用户名已存在");
        }
        String pwd = StringUtils.hasText(user.getPassword()) ? user.getPassword() : "123456";
        user.setPassword(SecureUtil.md5(pwd));
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        return save(user);
    }

    @Override
    public boolean updateUser(SysUser user) {
        SysUser exist = getByUsername(user.getUsername());
        if (exist != null && !exist.getId().equals(user.getId())) {
            throw new BusinessException("用户名已存在");
        }
        // 密码为空则不修改
        user.setPassword(null);
        return updateById(user);
    }

    @Override
    public boolean resetPassword(Long id, String password) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setPassword(SecureUtil.md5(password));
        return updateById(user);
    }

    @Override
    public boolean changePassword(String oldPassword, String newPassword) {
        Long userId = UserContext.getUserId();
        SysUser user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!SecureUtil.md5(oldPassword).equals(user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        SysUser update = new SysUser();
        update.setId(userId);
        update.setPassword(SecureUtil.md5(newPassword));
        return updateById(update);
    }

    @Override
    public SysUser getByUsername(String username) {
        return getOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));
    }
}
