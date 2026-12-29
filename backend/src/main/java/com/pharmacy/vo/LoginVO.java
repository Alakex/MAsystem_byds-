package com.pharmacy.vo;

import com.pharmacy.common.model.LoginUser;
import com.pharmacy.entity.Menu;
import lombok.Data;

import java.util.List;

/**
 * 登录返回结果
 */
@Data
public class LoginVO {

    private String token;
    private LoginUser user;
    private List<Menu> menus;
    private List<String> permissions;
}
