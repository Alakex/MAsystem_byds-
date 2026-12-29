package com.pharmacy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.pharmacy.entity.ExpenseRecord;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;

public interface ExpenseRecordMapper extends BaseMapper<ExpenseRecord> {

    @Select("<script>" +
            "SELECT e.*, s.store_name, u.real_name AS operator_name, a.real_name AS approve_by_name " +
            "FROM expense_record e " +
            "LEFT JOIN sys_store s ON e.store_id = s.id " +
            "LEFT JOIN sys_user u ON e.operator_id = u.id " +
            "LEFT JOIN sys_user a ON e.approve_by = a.id " +
            "WHERE 1=1 " +
            "<if test='kw != null and kw != \"\"'> AND (e.expense_no LIKE CONCAT('%',#{kw},'%') OR e.description LIKE CONCAT('%',#{kw},'%')) </if>" +
            "<if test='status != null'> AND e.status = #{status} </if>" +
            "<if test='expenseType != null and expenseType != \"\"'> AND e.expense_type = #{expenseType} </if>" +
            "<if test='storeId != null'> AND e.store_id = #{storeId} </if>" +
            "ORDER BY e.id DESC" +
            "</script>")
    IPage<ExpenseRecord> selectExpensePage(IPage<ExpenseRecord> page,
                                           @Param("kw") String kw,
                                           @Param("status") Integer status,
                                           @Param("expenseType") String expenseType,
                                           @Param("storeId") Long storeId);

    /** 已支付的报销总额 */
    @Select("<script>SELECT IFNULL(SUM(amount),0) FROM expense_record WHERE status = 3 " +
            "<if test='storeId != null'> AND store_id = #{storeId} </if></script>")
    BigDecimal sumPaid(@Param("storeId") Long storeId);
}
