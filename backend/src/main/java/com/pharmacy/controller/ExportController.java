package com.pharmacy.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.pharmacy.common.annotation.RequireRole;
import com.pharmacy.common.util.DataScope;
import com.pharmacy.common.util.ExportUtil;
import com.pharmacy.entity.ExpenseRecord;
import com.pharmacy.entity.PaymentRecord;
import com.pharmacy.entity.SaleOrder;
import com.pharmacy.entity.Stock;
import com.pharmacy.entity.Store;
import com.pharmacy.service.ExpenseRecordService;
import com.pharmacy.service.PaymentRecordService;
import com.pharmacy.service.SaleOrderService;
import com.pharmacy.service.StockService;
import com.pharmacy.service.StoreService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 报表导出: 销售明细 / 库存明细 / 收付款 / 费用报销 / 财务汇总, 支持 Excel 与 PDF
 */
@RestController
@RequestMapping("/export")
public class ExportController {

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter D = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Resource
    private SaleOrderService saleOrderService;
    @Resource
    private StockService stockService;
    @Resource
    private PaymentRecordService paymentRecordService;
    @Resource
    private ExpenseRecordService expenseRecordService;
    @Resource
    private StoreService storeService;

    /** 销售明细 */
    @GetMapping("/sale")
    public void sale(HttpServletResponse response,
                     @RequestParam(required = false) String format,
                     @RequestParam(required = false) String kw,
                     @RequestParam(required = false) Long storeId,
                     @RequestParam(required = false) String startDate,
                     @RequestParam(required = false) String endDate) {
        Long scope = DataScope.storeId(storeId);
        // 明细粒度: 一个药品一行, 同时保留单据级金额, 便于对账
        List<Map<String, Object>> details = saleOrderService.exportDetail(kw, scope, startDate, endDate);
        String[] headers = {"销售单号", "门店", "会员", "药品名称", "规格", "单位", "数量",
                "销售单价", "本行金额", "应收金额", "折扣金额", "实收金额", "支付方式", "收银员", "销售时间"};
        List<Object[]> rows = new ArrayList<>();
        for (Map<String, Object> m : details) {
            rows.add(new Object[]{col(m, "order_no"), nvl(col(m, "store_name")), nvl(col(m, "member_name")),
                    nvl(col(m, "drug_name")), nvl(col(m, "spec")), nvl(col(m, "unit")), col(m, "quantity"),
                    col(m, "sale_price"), col(m, "amount"), col(m, "total_amount"),
                    col(m, "discount_amount"), col(m, "pay_amount"), nvl(col(m, "payment_method")),
                    nvl(col(m, "operator_name")), dtAny(col(m, "create_time"))});
        }
        ExportUtil.export(response, format, "销售明细表", "销售明细报表",
                ExportUtil.condition("门店", storeName(scope), "关键字", kw,
                        "开始日期", startDate, "结束日期", endDate,
                        "明细行数", String.valueOf(rows.size())), headers, rows);
    }

    /** 库存明细 */
    @GetMapping("/stock")
    public void stock(HttpServletResponse response,
                      @RequestParam(required = false) String format,
                      @RequestParam(required = false) String kw,
                      @RequestParam(required = false) Long storeId,
                      @RequestParam(required = false) Integer expiryStatus,
                      @RequestParam(required = false) Boolean warningOnly) {
        Long scope = DataScope.storeId(storeId);
        IPage<Stock> page = stockService.pageQuery(1, 5000, kw, scope, expiryStatus, warningOnly);
        String[] headers = {"药品编码", "药品名称", "规格", "单位", "所属门店", "批号",
                "库存数量", "预警值", "生产日期", "有效期至", "效期状态", "过期警示", "更新时间"};
        List<Object[]> rows = new ArrayList<>();
        for (Stock s : page.getRecords()) {
            rows.add(new Object[]{s.getDrugCode(), s.getDrugName(), s.getSpec(), s.getUnit(), s.getStoreName(),
                    s.getBatchNo(), s.getQuantity(), s.getWarningQuantity(), d(s.getProductionDate()),
                    d(s.getExpiryDate()), expiryLabel(s.getExpiryStatus()), warningText(s),
                    dt(s.getUpdateTime())});
        }
        ExportUtil.export(response, format, "库存明细表", "库存明细报表",
                ExportUtil.condition("门店", storeName(scope), "关键字", kw,
                        "库存预警", Boolean.TRUE.equals(warningOnly) ? "仅看预警" : null), headers, rows);
    }

    /** 收付款记录 */
    @GetMapping("/payment")
    @RequireRole({"admin", "manager"})
    public void payment(HttpServletResponse response,
                        @RequestParam(required = false) String format,
                        @RequestParam(required = false) String kw,
                        @RequestParam(required = false) Integer type,
                        @RequestParam(required = false) Integer bizType) {
        IPage<PaymentRecord> page = paymentRecordService.pageQuery(1, 5000, type, bizType, kw, DataScope.storeId(null));
        String[] headers = {"收付款单号", "类型", "关联单号", "金额", "支付方式", "状态", "备注", "操作人", "时间"};
        List<Object[]> rows = new ArrayList<>();
        for (PaymentRecord p : page.getRecords()) {
            rows.add(new Object[]{p.getPaymentNo(), p.getType() != null && p.getType() == 1 ? "付款" : "收款",
                    p.getBizNo(), p.getAmount(), p.getPayMethod(), p.getStatus() != null && p.getStatus() == 1 ? "已完成" : "处理中",
                    nvl(p.getRemark()), nvl(p.getOperatorName()), dt(p.getCreateTime())});
        }
        ExportUtil.export(response, format, "收付款明细表", "收付款明细报表",
                ExportUtil.condition("关键字", kw), headers, rows);
    }

    /** 费用报销 */
    @GetMapping("/expense")
    @RequireRole({"admin", "manager"})
    public void expense(HttpServletResponse response,
                        @RequestParam(required = false) String format,
                        @RequestParam(required = false) String kw,
                        @RequestParam(required = false) Integer status,
                        @RequestParam(required = false) String expenseType) {
        IPage<ExpenseRecord> page = expenseRecordService.pageQuery(1, 5000, kw, status, expenseType, DataScope.storeId(null));
        String[] headers = {"报销单号", "费用类型", "所属门店", "报销金额", "费用日期", "说明", "状态", "申请人", "审批人", "申请时间"};
        List<Object[]> rows = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (ExpenseRecord e : page.getRecords()) {
            rows.add(new Object[]{e.getExpenseNo(), e.getExpenseType(), nvl(e.getStoreName()), e.getAmount(),
                    d(e.getExpenseDate()), nvl(e.getDescription()), expenseStatus(e.getStatus()),
                    nvl(e.getOperatorName()), nvl(e.getApproveByName()), dt(e.getCreateTime())});
            if (e.getAmount() != null) {
                total = total.add(e.getAmount());
            }
        }
        ExportUtil.export(response, format, "费用报销明细表", "费用报销明细报表(合计 " + total + " 元)",
                ExportUtil.condition("关键字", kw), headers, rows);
    }

    /** 财务报表: 月度收支汇总 */
    @GetMapping("/finance")
    @RequireRole({"admin", "manager"})
    @SuppressWarnings("unchecked")
    public void finance(HttpServletResponse response,
                        @RequestParam(required = false) String format) {
        Map<String, Object> report = paymentRecordService.report(DataScope.storeId(null));
        Map<String, Object> total = (Map<String, Object>) report.getOrDefault("total", Map.of());
        List<Map<String, Object>> monthly = (List<Map<String, Object>>) report.getOrDefault("monthly", List.of());
        String[] headers = {"月份", "收入(元)", "支出(元)", "净额(元)"};
        List<Object[]> rows = new ArrayList<>();
        BigDecimal sumIncome = BigDecimal.ZERO;
        BigDecimal sumExpense = BigDecimal.ZERO;
        for (Map<String, Object> m : monthly) {
            BigDecimal income = decimal(m.get("income"));
            BigDecimal expense = decimal(m.get("expense"));
            sumIncome = sumIncome.add(income);
            sumExpense = sumExpense.add(expense);
            rows.add(new Object[]{m.get("month"), income, expense, income.subtract(expense)});
        }
        rows.add(new Object[]{"合计", sumIncome, sumExpense, sumIncome.subtract(sumExpense)});
        String subtitle = ExportUtil.condition("总收入", decimal(total.get("income")).toString(),
                "总支出", decimal(total.get("expense")).toString(),
                "报销支出", String.valueOf(report.getOrDefault("reimburse", "0")));
        ExportUtil.export(response, format, "财务报表", "财务收支报表(按月度汇总)", subtitle, headers, rows);
    }

    // ==================== 辅助 ====================

    private String storeName(Long storeId) {
        if (storeId == null || storeId < 0) {
            return "全部门店";
        }
        Store store = storeService.getById(storeId);
        return store == null ? String.valueOf(storeId) : store.getStoreName();
    }

    private static String nvl(String s) {
        return s == null ? "" : s;
    }

    private static String dt(LocalDateTime time) {
        return time == null ? "" : time.format(DT);
    }

    private static String d(LocalDate date) {
        return date == null ? "" : date.format(D);
    }

    private static String expiryLabel(Integer status) {
        if (status == null) {
            return "";
        }
        switch (status) {
            case 1:
                return "近效期";
            case 2:
                return "已过期";
            default:
                return "正常";
        }
    }

    private static String expenseStatus(Integer status) {
        if (status == null) {
            return "";
        }
        switch (status) {
            case 1:
                return "已批准";
            case 2:
                return "已驳回";
            case 3:
                return "已支付";
            default:
                return "待审批";
        }
    }

    /** 过期/效期/库存三重警示文案 */
    private static String warningText(Stock s) {
        StringBuilder sb = new StringBuilder();
        if (s.getExpiryStatus() != null && s.getExpiryStatus() == 2) {
            sb.append("已过期,禁止销售");
        } else if (s.getExpiryStatus() != null && s.getExpiryStatus() == 1) {
            sb.append("近效期,优先销售");
        }
        if (s.getQuantity() != null && s.getWarningQuantity() != null
                && s.getQuantity() <= s.getWarningQuantity()) {
            if (sb.length() > 0) {
                sb.append("; ");
            }
            sb.append("库存低于预警值");
        }
        return sb.toString();
    }

    /** Map 取值的空安全字符串版本 */
    private static String nvl(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    /** 兼容不同数据库/驱动返回的列名大小写与下划线命名 */
    private static Object col(Map<String, Object> m, String key) {
        if (m.containsKey(key)) {
            return m.get(key);
        }
        String upper = key.toUpperCase();
        if (m.containsKey(upper)) {
            return m.get(upper);
        }
        StringBuilder sb = new StringBuilder();
        boolean nextUpper = false;
        for (char c : key.toCharArray()) {
            if (c == '_') {
                nextUpper = true;
                continue;
            }
            sb.append(nextUpper ? Character.toUpperCase(c) : c);
            nextUpper = false;
        }
        return m.get(sb.toString());
    }

    /** 时间列可能是 LocalDateTime / Timestamp / String, 统一格式化 */
    private static String dtAny(Object v) {
        if (v == null) {
            return "";
        }
        if (v instanceof LocalDateTime) {
            return ((LocalDateTime) v).format(DT);
        }
        if (v instanceof java.sql.Timestamp) {
            return ((java.sql.Timestamp) v).toLocalDateTime().format(DT);
        }
        if (v instanceof java.util.Date) {
            return new java.sql.Timestamp(((java.util.Date) v).getTime()).toLocalDateTime().format(DT);
        }
        return String.valueOf(v);
    }

    private static BigDecimal decimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        }
        try {
            return new BigDecimal(value.toString());
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }
}
