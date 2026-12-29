package com.pharmacy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.pharmacy.entity.SaleOrder;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface SaleOrderMapper extends BaseMapper<SaleOrder> {

    @Select("<script>" +
            "SELECT so.*, s.store_name, m.name AS member_name, u.real_name AS operator_name " +
            "FROM sale_order so " +
            "LEFT JOIN sys_store s ON so.store_id = s.id " +
            "LEFT JOIN member m ON so.member_id = m.id " +
            "LEFT JOIN sys_user u ON so.operator_id = u.id " +
            "WHERE 1=1 " +
            "<if test='kw != null and kw != \"\"'> AND (so.order_no LIKE CONCAT('%',#{kw},'%') OR m.name LIKE CONCAT('%',#{kw},'%')) </if>" +
            "<if test='storeId != null'> AND so.store_id = #{storeId} </if>" +
            "<if test='startDate != null and startDate != \"\"'> AND DATE(so.create_time) &gt;= #{startDate} </if>" +
            "<if test='endDate != null and endDate != \"\"'> AND DATE(so.create_time) &lt;= #{endDate} </if>" +
            "ORDER BY so.id DESC" +
            "</script>")
    IPage<SaleOrder> selectSalePage(IPage<SaleOrder> page,
                                    @Param("kw") String kw,
                                    @Param("storeId") Long storeId,
                                    @Param("startDate") String startDate,
                                    @Param("endDate") String endDate);

    /**
     * 导出用销售明细: 一个药品一行, 带上药品名称/规格/数量/单价/金额
     */
    @Select("<script>" +
            "SELECT so.order_no, s.store_name, IFNULL(m.name,'') AS member_name, " +
            "d.drug_name, d.spec, d.unit, i.quantity, i.sale_price, i.amount, " +
            "so.total_amount, so.discount_amount, so.pay_amount, so.payment_method, " +
            "IFNULL(u.real_name,'') AS operator_name, so.create_time " +
            "FROM sale_order so " +
            "JOIN sale_order_item i ON i.order_id = so.id " +
            "LEFT JOIN drug d ON i.drug_id = d.id " +
            "LEFT JOIN sys_store s ON so.store_id = s.id " +
            "LEFT JOIN member m ON so.member_id = m.id " +
            "LEFT JOIN sys_user u ON so.operator_id = u.id " +
            "WHERE 1=1 " +
            "<if test='kw != null and kw != \"\"'> AND (so.order_no LIKE CONCAT('%',#{kw},'%') OR m.name LIKE CONCAT('%',#{kw},'%') OR d.drug_name LIKE CONCAT('%',#{kw},'%')) </if>" +
            "<if test='storeId != null'> AND so.store_id = #{storeId} </if>" +
            "<if test='startDate != null and startDate != \"\"'> AND DATE(so.create_time) &gt;= #{startDate} </if>" +
            "<if test='endDate != null and endDate != \"\"'> AND DATE(so.create_time) &lt;= #{endDate} </if>" +
            "ORDER BY so.id DESC, i.id ASC LIMIT 5000" +
            "</script>")
    List<Map<String, Object>> selectSaleDetail(@Param("kw") String kw,
                                              @Param("storeId") Long storeId,
                                              @Param("startDate") String startDate,
                                              @Param("endDate") String endDate);
}
