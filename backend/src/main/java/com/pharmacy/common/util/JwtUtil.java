package com.pharmacy.common.util;

import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTUtil;
import com.pharmacy.common.model.LoginUser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 工具类(Hutool实现)
 */
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expire}")
    private long expire;

    @Value("${jwt.header}")
    private String header;

    public String getHeader() {
        return header;
    }

    public String createToken(LoginUser user) {
        return JWT.create()
                .setPayload("uid", user.getId())
                .setPayload("username", user.getUsername())
                .setPayload("realName", user.getRealName())
                .setPayload("roleId", user.getRoleId())
                .setPayload("roleKey", user.getRoleKey())
                .setPayload("storeId", user.getStoreId())
                .setExpiresAt(new Date(System.currentTimeMillis() + expire * 1000))
                .setKey(secret.getBytes(StandardCharsets.UTF_8))
                .sign();
    }

    public LoginUser parseToken(String token) {
        try {
            JWT jwt = JWTUtil.parseToken(token);
            if (!jwt.setKey(secret.getBytes(StandardCharsets.UTF_8)).verify()) {
                return null;
            }
            LoginUser user = new LoginUser();
            user.setId(toLong(jwt.getPayload("uid")));
            user.setUsername(toStr(jwt.getPayload("username")));
            user.setRealName(toStr(jwt.getPayload("realName")));
            user.setRoleId(toLong(jwt.getPayload("roleId")));
            user.setRoleKey(toStr(jwt.getPayload("roleKey")));
            user.setStoreId(toLong(jwt.getPayload("storeId")));
            return user;
        } catch (Exception e) {
            return null;
        }
    }

    private String toStr(Object o) {
        return o == null ? null : String.valueOf(o);
    }

    private Long toLong(Object o) {
        if (o == null) {
            return null;
        }
        if (o instanceof Number) {
            return ((Number) o).longValue();
        }
        return Long.valueOf(o.toString());
    }
}
