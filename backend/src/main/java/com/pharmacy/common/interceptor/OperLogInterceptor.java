package com.pharmacy.common.interceptor;

import cn.hutool.json.JSONUtil;
import com.pharmacy.common.model.LoginUser;
import com.pharmacy.common.util.UserContext;
import com.pharmacy.entity.SysOperLog;
import com.pharmacy.service.SysOperLogService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 操作日志拦截器: 记录 POST/PUT/DELETE 写操作
 */
@Component
public class OperLogInterceptor implements HandlerInterceptor {

    @Resource
    private SysOperLogService sysOperLogService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String method = request.getMethod();
        boolean write = "POST".equals(method) || "PUT".equals(method) || "DELETE".equals(method);
        if (write && !request.getRequestURI().startsWith("/auth/login")) {
            request.setAttribute("oper_start", System.currentTimeMillis());
            request.setAttribute("oper_user", UserContext.get());
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        Object start = request.getAttribute("oper_start");
        if (!(start instanceof Long)) {
            return;
        }
        try {
            LoginUser user = (LoginUser) request.getAttribute("oper_user");
            SysOperLog log = new SysOperLog();
            log.setUsername(user == null ? "匿名"
                    : (user.getRealName() != null ? user.getRealName() : user.getUsername()));
            log.setOperation(request.getMethod() + " " + request.getRequestURI());
            log.setMethod(request.getMethod());
            String params = JSONUtil.toJsonStr(request.getParameterMap());
            if (params != null && params.length() > 1000) {
                params = params.substring(0, 1000);
            }
            log.setParams(params);
            log.setIp(request.getRemoteAddr());
            log.setStatus(ex == null && response.getStatus() < 400 ? 1 : 0);
            log.setCostTime(System.currentTimeMillis() - (Long) start);
            sysOperLogService.save(log);
        } catch (Exception ignored) {
            // 日志记录失败不影响主流程
        }
    }
}
