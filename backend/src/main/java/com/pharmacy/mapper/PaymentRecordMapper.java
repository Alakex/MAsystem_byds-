package com.pharmacy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.pharmacy.entity.PaymentRecord;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface PaymentRecordMapper extends BaseMapper<PaymentRecord> {

    @Select("<script>" +
            "SELECT pr.*, u.real_name AS operator_name " +
            "FROM payment_record pr " +
            "LEFT JOIN sys_user u ON pr.operator_id = u.id " +
            "WHERE 1=1 " +
            "<if test='type != null'> AND pr.type = #{type} </if>" +
            "<if test='bizType != null'> AND pr.biz_type = #{bizType} </if>" +
            "<if test='kw != null and kw != \"\"'> AND (pr.payment_no LIKE CONCAT('%',#{kw},'%') OR pr.biz_no LIKE CONCAT('%',#{kw},'%')) </if>" +
            "<if test='storeId != null'> AND (pr.operator_id IN (SELECT id FROM sys_user WHERE store_id = #{storeId}) OR (pr.biz_type = 2 AND pr.biz_id IN (SELECT id FROM sale_order WHERE store_id = #{storeId})) OR (pr.biz_type = 1 AND pr.biz_id IN (SELECT id FROM purchase_order WHERE store_id = #{storeId}))) </if>" +
            "ORDER BY pr.id DESC" +
            "</script>")
    IPage<PaymentRecord> selectPaymentPage(IPage<PaymentRecord> page,
                                           @Param("type") Integer type,
                                           @Param("bizType") Integer bizType,
                                           @Param("kw") String kw,
                                           @Param("storeId") Long storeId);

    /** 销售对账：销售单应收 vs 已收款 */
    @Select("<script>SELECT o.id, o.order_no, o.total_amount, o.pay_amount, o.payment_method, o.create_time, " +
            "IFNULL((SELECT SUM(pr.amount) FROM payment_record pr WHERE pr.biz_type = 2 AND pr.biz_id = o.id), 0) AS received " +
            "FROM sale_order o WHERE 1=1 " +
            "<if test='storeId != null'> AND o.store_id = #{storeId} </if>" +
            "ORDER BY o.id DESC LIMIT 300</script>")
    List<Map<String, Object>> reconcileSale(@Param("storeId") Long storeId);

    /** 按月收支 */
    @Select("<script>SELECT DATE_FORMAT(pr.create_time,'%Y-%m') AS month, " +
            "IFNULL(SUM(CASE WHEN pr.type = 2 THEN pr.amount ELSE 0 END),0) AS income, " +
            "IFNULL(SUM(CASE WHEN pr.type = 1 THEN pr.amount ELSE 0 END),0) AS expense " +
            "FROM payment_record pr WHERE 1=1 " +
            "<if test='storeId != null'> AND (pr.operator_id IN (SELECT id FROM sys_user WHERE store_id = #{storeId}) OR (pr.biz_type = 2 AND pr.biz_id IN (SELECT id FROM sale_order WHERE store_id = #{storeId})) OR (pr.biz_type = 1 AND pr.biz_id IN (SELECT id FROM purchase_order WHERE store_id = #{storeId}))) </if>" +
            "GROUP BY DATE_FORMAT(pr.create_time,'%Y-%m') ORDER BY month</script>")
    List<Map<String, Object>> monthlyReport(@Param("storeId") Long storeId);

    /** 收支合计 */
    @Select("<script>SELECT IFNULL(SUM(CASE WHEN pr.type = 2 THEN pr.amount ELSE 0 END),0) AS income, " +
            "IFNULL(SUM(CASE WHEN pr.type = 1 THEN pr.amount ELSE 0 END),0) AS expense " +
            "FROM payment_record pr WHERE 1=1 " +
            "<if test='storeId != null'> AND (pr.operator_id IN (SELECT id FROM sys_user WHERE store_id = #{storeId}) OR (pr.biz_type = 2 AND pr.biz_id IN (SELECT id FROM sale_order WHERE store_id = #{storeId})) OR (pr.biz_type = 1 AND pr.biz_id IN (SELECT id FROM purchase_order WHERE store_id = #{storeId}))) </if>" + "</script>")
    Map<String, Object> totalReport(@Param("storeId") Long storeId);
}
