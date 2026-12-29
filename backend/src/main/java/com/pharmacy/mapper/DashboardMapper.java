package com.pharmacy.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 报表统计(聚合查询)
 */
public interface DashboardMapper {

    @Select("SELECT IFNULL(SUM(pay_amount),0) FROM sale_order WHERE DATE(create_time) = CURDATE()")
    BigDecimal sumTodaySales();

    @Select("SELECT IFNULL(SUM(pay_amount),0) FROM sale_order WHERE DATE_FORMAT(create_time,'%Y-%m') = DATE_FORMAT(CURDATE(),'%Y-%m')")
    BigDecimal sumMonthSales();

    @Select("SELECT COUNT(*) FROM drug WHERE deleted = 0")
    Long countDrug();

    @Select("SELECT COUNT(*) FROM member")
    Long countMember();

    @Select("SELECT COUNT(*) FROM sys_store WHERE IFNULL(store_type,1) = 1")
    Long countStore();

    @Select("SELECT COUNT(*) FROM sys_store")
    Long countAllStore();

    @Select("SELECT COUNT(*) FROM stock WHERE quantity > 0 AND quantity <= warning_quantity")
    Long countLowStock();

    @Select("SELECT COUNT(*) FROM stock WHERE expiry_date BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 90 DAY)")
    Long countExpirySoon();

    @Select("SELECT COUNT(*) FROM stock WHERE quantity > 0 AND expiry_date < CURDATE()")
    Long countExpired();

    @Select("SELECT COUNT(*) FROM stock WHERE store_id = #{storeId} AND quantity > 0 AND expiry_date < CURDATE()")
    Long countExpiredByStore(@Param("storeId") Long storeId);

    @Select("SELECT COUNT(*) FROM sale_order WHERE DATE(create_time) = CURDATE()")
    Long countTodayOrders();

    @Select("SELECT DATE_FORMAT(create_time,'%m-%d') AS date, IFNULL(SUM(pay_amount),0) AS amount " +
            "FROM sale_order WHERE create_time >= DATE_SUB(CURDATE(), INTERVAL #{days} DAY) " +
            "GROUP BY DATE_FORMAT(create_time,'%m-%d') ORDER BY date")
    List<Map<String, Object>> salesTrend(@Param("days") int days);

    @Select("SELECT c.category_name AS name, IFNULL(SUM(i.amount),0) AS value " +
            "FROM sale_order_item i JOIN drug d ON i.drug_id = d.id " +
            "LEFT JOIN drug_category c ON d.category_id = c.id " +
            "GROUP BY c.id, c.category_name ORDER BY value DESC LIMIT 10")
    List<Map<String, Object>> categorySales();

    @Select("SELECT s.store_name AS name, IFNULL(SUM(o.pay_amount),0) AS value " +
            "FROM sys_store s LEFT JOIN sale_order o ON s.id = o.store_id " +
            "WHERE IFNULL(s.store_type,1) = 1 " +
            "GROUP BY s.id, s.store_name ORDER BY value DESC")
    List<Map<String, Object>> storeSales();

    /**
     * 各门店本月经营情况: 营业额 / 成本 / 费用 / 毛利 / 净利润 / 订单数
     * 成本按药品档案的进货价(drug.purchase_price) * 销售数量估算
     */
    @Select("SELECT s.id AS storeId, s.store_name AS storeName, " +
            "IFNULL(r.revenue,0) AS revenue, IFNULL(r.orders,0) AS orders, " +
            "IFNULL(c.cost,0) AS cost, IFNULL(e.expense,0) AS expense, " +
            "(IFNULL(r.revenue,0) - IFNULL(c.cost,0) - IFNULL(e.expense,0)) AS profit " +
            "FROM sys_store s " +
            "LEFT JOIN (SELECT store_id, SUM(pay_amount) AS revenue, COUNT(*) AS orders FROM sale_order " +
            "  WHERE DATE_FORMAT(create_time,'%Y-%m') = DATE_FORMAT(CURDATE(),'%Y-%m') GROUP BY store_id) r ON r.store_id = s.id " +
            "LEFT JOIN (SELECT o.store_id, SUM(i.quantity * IFNULL(d.purchase_price,0)) AS cost " +
            "  FROM sale_order_item i JOIN sale_order o ON o.id = i.order_id LEFT JOIN drug d ON d.id = i.drug_id " +
            "  WHERE DATE_FORMAT(o.create_time,'%Y-%m') = DATE_FORMAT(CURDATE(),'%Y-%m') GROUP BY o.store_id) c ON c.store_id = s.id " +
            "LEFT JOIN (SELECT store_id, SUM(amount) AS expense FROM expense_record " +
            "  WHERE status IN (1,3) AND DATE_FORMAT(expense_date,'%Y-%m') = DATE_FORMAT(CURDATE(),'%Y-%m') GROUP BY store_id) e ON e.store_id = s.id " +
            "WHERE IFNULL(s.store_type,1) = 1 " +
            "ORDER BY revenue DESC")
    List<Map<String, Object>> storeMonthly();

    @Select("SELECT d.drug_name AS name, IFNULL(SUM(i.quantity),0) AS value " +
            "FROM sale_order_item i JOIN drug d ON i.drug_id = d.id " +
            "GROUP BY d.id, d.drug_name ORDER BY value DESC LIMIT 10")
    List<Map<String, Object>> topDrugs();

    @Select("SELECT c.category_name AS name, IFNULL(SUM(st.quantity),0) AS value " +
            "FROM stock st JOIN drug d ON st.drug_id = d.id " +
            "LEFT JOIN drug_category c ON d.category_id = c.id " +
            "GROUP BY c.id, c.category_name ORDER BY value DESC")
    List<Map<String, Object>> stockByCategory();

    /* ==================== 按门店 / 按操作员的工作台统计 ==================== */

    @Select("SELECT IFNULL(SUM(pay_amount),0) FROM sale_order WHERE store_id = #{storeId} AND DATE(create_time) = CURDATE()")
    BigDecimal sumTodaySalesByStore(@Param("storeId") Long storeId);

    @Select("SELECT IFNULL(SUM(pay_amount),0) FROM sale_order WHERE store_id = #{storeId} AND DATE_FORMAT(create_time,'%Y-%m') = DATE_FORMAT(CURDATE(),'%Y-%m')")
    BigDecimal sumMonthSalesByStore(@Param("storeId") Long storeId);

    @Select("SELECT COUNT(*) FROM sale_order WHERE store_id = #{storeId} AND DATE(create_time) = CURDATE()")
    Long countTodayOrdersByStore(@Param("storeId") Long storeId);

    @Select("SELECT COUNT(*) FROM stock WHERE store_id = #{storeId} AND quantity > 0 AND quantity <= warning_quantity")
    Long countLowStockByStore(@Param("storeId") Long storeId);

    @Select("SELECT COUNT(*) FROM stock WHERE store_id = #{storeId} AND expiry_date BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 90 DAY)")
    Long countExpirySoonByStore(@Param("storeId") Long storeId);

    @Select("SELECT COUNT(DISTINCT drug_id) FROM stock WHERE store_id = #{storeId} AND quantity > 0")
    Long countDrugKindsByStore(@Param("storeId") Long storeId);

    @Select("SELECT IFNULL(SUM(quantity),0) FROM stock WHERE store_id = #{storeId}")
    Long sumStockByStore(@Param("storeId") Long storeId);

    @Select("SELECT COUNT(*) FROM sale_order WHERE operator_id = #{userId} AND DATE(create_time) = CURDATE()")
    Long countTodayOrdersByOperator(@Param("userId") Long userId);

    @Select("SELECT IFNULL(SUM(pay_amount),0) FROM sale_order WHERE operator_id = #{userId} AND DATE(create_time) = CURDATE()")
    BigDecimal sumTodaySalesByOperator(@Param("userId") Long userId);

    @Select("SELECT DATE_FORMAT(create_time,'%m-%d') AS date, IFNULL(SUM(pay_amount),0) AS amount " +
            "FROM sale_order WHERE store_id = #{storeId} AND create_time >= DATE_SUB(CURDATE(), INTERVAL #{days} DAY) " +
            "GROUP BY DATE_FORMAT(create_time,'%m-%d') ORDER BY date")
    List<Map<String, Object>> salesTrendByStore(@Param("storeId") Long storeId, @Param("days") int days);

    @Select("SELECT d.drug_name AS name, IFNULL(SUM(i.quantity),0) AS value " +
            "FROM sale_order_item i JOIN sale_order o ON i.order_id = o.id JOIN drug d ON i.drug_id = d.id " +
            "WHERE o.store_id = #{storeId} " +
            "GROUP BY d.id, d.drug_name ORDER BY value DESC LIMIT 10")
    List<Map<String, Object>> topDrugsByStore(@Param("storeId") Long storeId);

    @Select("SELECT store_name FROM sys_store WHERE id = #{id}")
    String selectStoreName(@Param("id") Long id);

    @Select("<script>SELECT d.drug_name AS drugName, s.batch_no AS batchNo, s.quantity AS quantity, " +
            "s.warning_quantity AS warningQuantity, s.expiry_date AS expiryDate, st.store_name AS storeName " +
            "FROM stock s JOIN drug d ON s.drug_id = d.id LEFT JOIN sys_store st ON s.store_id = st.id " +
            "WHERE s.quantity &lt;= s.warning_quantity " +
            "<if test='storeId != null'> AND s.store_id = #{storeId} </if>" +
            "ORDER BY s.quantity ASC LIMIT 5</script>")
    List<Map<String, Object>> lowStockTop(@Param("storeId") Long storeId);

    /* ==================== 菜单角标(可按门店) ==================== */

    @Select("<script>SELECT COUNT(*) FROM stock WHERE quantity &gt; 0 AND quantity &lt;= warning_quantity " +
            "<if test='storeId != null'> AND store_id = #{storeId} </if></script>")
    Long countLowStockScope(@Param("storeId") Long storeId);

    @Select("<script>SELECT COUNT(*) FROM stock WHERE quantity &gt; 0 " +
            "AND expiry_date BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 90 DAY) " +
            "<if test='storeId != null'> AND store_id = #{storeId} </if></script>")
    Long countExpirySoonScope(@Param("storeId") Long storeId);

    @Select("<script>SELECT COUNT(*) FROM stock WHERE quantity &gt; 0 AND expiry_date &lt; CURDATE() " +
            "<if test='storeId != null'> AND store_id = #{storeId} </if></script>")
    Long countExpiredScope(@Param("storeId") Long storeId);

    /* ==================== 待办事项 ==================== */

    @Select("<script>SELECT COUNT(*) FROM delivery_order WHERE status = 1 " +
            "<if test='storeId != null'> AND to_store_id = #{storeId} </if></script>")
    Long countPendingReceive(@Param("storeId") Long storeId);

    @Select("<script>SELECT COUNT(*) FROM stock_check WHERE status = 0 " +
            "<if test='storeId != null'> AND store_id = #{storeId} </if></script>")
    Long countChecking(@Param("storeId") Long storeId);

    @Select("<script>SELECT COUNT(*) FROM expense_record WHERE status = 0 " +
            "<if test='storeId != null'> AND store_id = #{storeId} </if></script>")
    Long countPendingExpense(@Param("storeId") Long storeId);

    @Select("<script>SELECT COUNT(*) FROM purchase_plan WHERE status = 1 " +
            "<if test='storeId != null'> AND store_id = #{storeId} </if></script>")
    Long countSubmittedPlan(@Param("storeId") Long storeId);
}
