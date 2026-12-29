package com.pharmacy.controller;

import com.pharmacy.common.Result;
import com.pharmacy.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import java.util.Map;

/**
 * 数据看板/报表统计
 */
@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    @Resource
    private DashboardService dashboardService;

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        return Result.ok(dashboardService.overview());
    }

    /**
     * 首页工作台(按角色返回不同口径)
     */
    @GetMapping("/workbench")
    public Result<Map<String, Object>> workbench() {
        return Result.ok(dashboardService.workbench());
    }

    /**
     * 左侧菜单小红点(badge)数量
     */
    @GetMapping("/badges")
    public Result<Map<String, Object>> badges() {
        return Result.ok(dashboardService.badges());
    }
}
