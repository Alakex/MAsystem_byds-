package com.pharmacy.common.util;

import com.pharmacy.common.exception.BusinessException;
import com.pharmacy.common.model.LoginUser;

/**
 * 数据权限(门店/仓库维度)
 * <p>
 * 规则: 超级管理员可查看全部门店数据; 店长、店员、仓管员等角色只能查看和操作
 * 自己所属门店(仓库)的数据。前端传来的 storeId 对非管理员一律忽略,
 * 统一以登录令牌中的 storeId 为准, 避免越权查看其他门店数据。
 */
public class DataScope {

    /** 超级管理员角色标识 */
    public static final String ROLE_ADMIN = "admin";

    private DataScope() {
    }

    public static boolean isAdmin() {
        LoginUser user = UserContext.get();
        return user != null && ROLE_ADMIN.equals(user.getRoleKey());
    }

    /**
     * 列表查询的过滤门店: 管理员按请求参数(可为空=全部), 其余角色强制本门店
     */
    public static Long storeId(Long requested) {
        if (isAdmin()) {
            return requested;
        }
        Long own = UserContext.getStoreId();
        // 非管理员但没有绑定门店, 返回 -1 使其查不到任何数据(而不是退化成查全部)
        return own == null ? -1L : own;
    }

    /**
     * 当前用户所属门店(用于新增单据时的默认归属)
     */
    public static Long currentStoreId() {
        if (isAdmin()) {
            return UserContext.getStoreId();
        }
        Long own = UserContext.getStoreId();
        if (own == null) {
            throw new BusinessException("当前账号未绑定门店, 请联系管理员");
        }
        return own;
    }

    /**
     * 校验单据是否属于当前用户所在门店(详情、修改类操作使用)
     */
    public static void checkStore(Long storeId) {
        if (isAdmin() || storeId == null) {
            return;
        }
        Long own = UserContext.getStoreId();
        if (own == null || !own.equals(storeId)) {
            throw new BusinessException(403, "无权查看或操作其他门店的数据");
        }
    }

    /**
     * 校验来源/目标门店是否包含当前用户所在门店(调拨单、配送单使用)
     */
    public static void checkStoreIn(Long... storeIds) {
        if (isAdmin() || storeIds == null) {
            return;
        }
        Long own = UserContext.getStoreId();
        if (own == null) {
            throw new BusinessException(403, "当前账号未绑定门店");
        }
        for (Long id : storeIds) {
            if (own.equals(id)) {
                return;
            }
        }
        throw new BusinessException(403, "无权查看或操作其他门店的数据");
    }
}
