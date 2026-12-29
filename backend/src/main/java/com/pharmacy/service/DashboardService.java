package com.pharmacy.service;

import cn.hutool.core.date.DateUtil;
import com.pharmacy.common.model.LoginUser;
import com.pharmacy.common.util.DataScope;
import com.pharmacy.common.util.UserContext;
import com.pharmacy.mapper.DashboardMapper;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 报表统计服务
 */
@Service
public class DashboardService {

    @Resource
    private DashboardMapper dashboardMapper;

    /**
     * 全局经营总览(总部视角)
     */
    public Map<String, Object> overview() {
        Map<String, Object> map = new HashMap<>();
        map.put("todaySales", dashboardMapper.sumTodaySales());
        map.put("monthSales", dashboardMapper.sumMonthSales());
        map.put("drugCount", dashboardMapper.countDrug());
        map.put("memberCount", dashboardMapper.countMember());
        map.put("storeCount", dashboardMapper.countStore());
        map.put("lowStockCount", dashboardMapper.countLowStock());
        map.put("expirySoonCount", dashboardMapper.countExpirySoon());
        map.put("expiredCount", dashboardMapper.countExpired());
        map.put("todayOrderCount", dashboardMapper.countTodayOrders());
        map.put("salesTrend", dashboardMapper.salesTrend(14));
        map.put("categorySales", dashboardMapper.categorySales());
        map.put("storeSales", dashboardMapper.storeSales());
        map.put("topDrugs", dashboardMapper.topDrugs());
        map.put("stockByCategory", dashboardMapper.stockByCategory());
        return map;
    }

    /**
     * 首页工作台: 按当前登录人的角色返回不同口径的数据
     * <p>
     * 管理员(admin)  —— 全部门店的经营总览 + 全局待办
     * 店长(manager)  —— 本店的经营数据 + 本店待办
     * 店员(staff)    —— 本店数据 + 本人的收银业绩
     */
    public Map<String, Object> workbench() {
        Map<String, Object> map = new HashMap<>(overview());

        LoginUser user = UserContext.get();
        String roleKey = user == null ? null : user.getRoleKey();
        Long storeId = user == null ? null : user.getStoreId();
        Long userId = user == null ? null : user.getId();

        map.put("roleKey", roleKey);
        map.put("storeId", storeId);
        map.put("storeName", storeId == null ? "全部门店" : dashboardMapper.selectStoreName(storeId));
        map.put("today", DateUtil.today());

        // 待办事项(按门店过滤, 管理员看全部)
        map.put("todoReceive", dashboardMapper.countPendingReceive(storeId));
        map.put("todoCheck", dashboardMapper.countChecking(storeId));
        map.put("todoExpense", dashboardMapper.countPendingExpense(storeId));
        map.put("todoPlan", dashboardMapper.countSubmittedPlan(storeId));
        map.put("lowStockList", dashboardMapper.lowStockTop(storeId));
        map.put("expiredCount", dashboardMapper.countExpiredScope(storeId));
        map.put("shopCount", dashboardMapper.countStore());

        // 管理员: 各门店本月经营情况(营业额/成本/费用/净利润)
        if (DataScope.isAdmin()) {
            List<Map<String, Object>> monthly = dashboardMapper.storeMonthly();
            map.put("storeMonthly", monthly);
            BigDecimal revenue = BigDecimal.ZERO, cost = BigDecimal.ZERO;
            BigDecimal expense = BigDecimal.ZERO, profit = BigDecimal.ZERO;
            for (Map<String, Object> row : monthly) {
                revenue = revenue.add(dec(row.get("revenue")));
                cost = cost.add(dec(row.get("cost")));
                expense = expense.add(dec(row.get("expense")));
                profit = profit.add(dec(row.get("profit")));
            }
            map.put("monthlyRevenue", revenue);
            map.put("monthlyCost", cost);
            map.put("monthlyExpense", expense);
            map.put("monthlyProfit", profit);
        }

        // 门店维度的经营数据
        if (storeId != null) {
            map.put("storeTodaySales", dashboardMapper.sumTodaySalesByStore(storeId));
            map.put("storeMonthSales", dashboardMapper.sumMonthSalesByStore(storeId));
            map.put("storeTodayOrderCount", dashboardMapper.countTodayOrdersByStore(storeId));
            map.put("storeLowStockCount", dashboardMapper.countLowStockByStore(storeId));
            map.put("storeExpirySoonCount", dashboardMapper.countExpirySoonByStore(storeId));
            map.put("storeExpiredCount", dashboardMapper.countExpiredByStore(storeId));
            map.put("storeDrugKinds", dashboardMapper.countDrugKindsByStore(storeId));
            map.put("storeStockTotal", dashboardMapper.sumStockByStore(storeId));
            map.put("storeSalesTrend", dashboardMapper.salesTrendByStore(storeId, 14));
            map.put("storeTopDrugs", dashboardMapper.topDrugsByStore(storeId));
        } else {
            map.put("storeSalesTrend", dashboardMapper.salesTrend(14));
            map.put("storeTopDrugs", dashboardMapper.topDrugs());
        }

        // 店员本人的收银业绩
        if (userId != null) {
            map.put("myTodayOrderCount", dashboardMapper.countTodayOrdersByOperator(userId));
            map.put("myTodaySales", dashboardMapper.sumTodaySalesByOperator(userId));
        }
        return map;
    }

    /**
     * 左侧菜单小红点: 按当前登录人的门店口径返回各类待处理数量
     */
    public Map<String, Object> badges() {
        LoginUser user = UserContext.get();
        Long storeId = user == null ? null : user.getStoreId();
        Map<String, Object> map = new HashMap<>();
        map.put("lowStock", nvl(dashboardMapper.countLowStockScope(storeId)));
        map.put("expired", nvl(dashboardMapper.countExpiredScope(storeId)));
        map.put("expirySoon", nvl(dashboardMapper.countExpirySoonScope(storeId)));
        map.put("receive", nvl(dashboardMapper.countPendingReceive(storeId)));
        map.put("checking", nvl(dashboardMapper.countChecking(storeId)));
        map.put("expense", nvl(dashboardMapper.countPendingExpense(storeId)));
        map.put("plan", nvl(dashboardMapper.countSubmittedPlan(storeId)));
        return map;
    }

    private long nvl(Long v) {
        return v == null ? 0L : v;
    }

    private BigDecimal dec(Object v) {
        if (v == null) {
            return BigDecimal.ZERO;
        }
        if (v instanceof BigDecimal) {
            return (BigDecimal) v;
        }
        return new BigDecimal(v.toString());
    }
}
