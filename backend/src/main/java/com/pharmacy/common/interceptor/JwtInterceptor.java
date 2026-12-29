package com.pharmacy.common.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pharmacy.common.Result;
import com.pharmacy.common.annotation.RequireRole;
import com.pharmacy.common.model.LoginUser;
import com.pharmacy.common.util.JwtUtil;
import com.pharmacy.common.util.UserContext;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * JWT 登录校验 + 角色校验拦截器
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Resource
    private JwtUtil jwtUtil;

    @Resource
    private ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String token = request.getHeader(jwtUtil.getHeader());
        if (token == null || token.trim().isEmpty()) {
            writeError(response, Result.UNAUTHORIZED, "未登录或登录已过期");
            return false;
        }
        LoginUser user = jwtUtil.parseToken(token.trim());
        if (user == null) {
            writeError(response, Result.UNAUTHORIZED, "登录状态无效,请重新登录");
            return false;
        }
        UserContext.set(user);

        // 角色校验
        if (handler instanceof HandlerMethod) {
            HandlerMethod hm = (HandlerMethod) handler;
            RequireRole rr = hm.getMethodAnnotation(RequireRole.class);
            if (rr == null) {
                rr = hm.getBeanType().getAnnotation(RequireRole.class);
            }
            if (rr != null) {
                boolean allowed = false;
                for (String role : rr.value()) {
                    if (role.equals(user.getRoleKey())) {
                        allowed = true;
                        break;
                    }
                }
                if (!allowed) {
                    UserContext.clear();
                    writeError(response, Result.FORBIDDEN, "无权限访问该资源");
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    private void writeError(HttpServletResponse response, int code, String msg) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(Result.fail(code, msg)));
    }
}
