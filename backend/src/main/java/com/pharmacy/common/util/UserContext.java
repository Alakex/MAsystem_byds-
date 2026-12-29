package com.pharmacy.common.util;

import com.pharmacy.common.model.LoginUser;

/**
 * 当前登录用户线程上下文
 */
public class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static Long getUserId() {
        LoginUser user = HOLDER.get();
        return user == null ? null : user.getId();
    }

    public static Long getStoreId() {
        LoginUser user = HOLDER.get();
        return user == null ? null : user.getStoreId();
    }

    public static String getRoleKey() {
        LoginUser user = HOLDER.get();
        return user == null ? null : user.getRoleKey();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
