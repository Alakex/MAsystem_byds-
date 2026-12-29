package com.pharmacy.common.model;

import lombok.Data;

/**
 * 登录用户信息(写入JWT/线程上下文)
 */
@Data
public class LoginUser {

    private Long id;
    private String username;
    private String realName;
    private Long roleId;
    private String roleKey;
    private Long storeId;
}
