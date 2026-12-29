package com.pharmacy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.pharmacy.entity.PurchasePlan;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface PurchasePlanMapper extends BaseMapper<PurchasePlan> {

    @Select("<script>" +
            "SELECT p.*, sp.supplier_name, s.store_name, u.real_name AS create_by_name " +
            "FROM purchase_plan p " +
            "LEFT JOIN supplier sp ON p.supplier_id = sp.id " +
            "LEFT JOIN sys_store s ON p.store_id = s.id " +
            "LEFT JOIN sys_user u ON p.create_by = u.id " +
            "WHERE 1=1 " +
            "<if test='kw != null and kw != \"\"'> AND (p.plan_no LIKE CONCAT('%',#{kw},'%') OR sp.supplier_name LIKE CONCAT('%',#{kw},'%')) </if>" +
            "<if test='status != null'> AND p.status = #{status} </if>" +
            "<if test='storeId != null'> AND p.store_id = #{storeId} </if>" +
            "ORDER BY p.id DESC" +
            "</script>")
    IPage<PurchasePlan> selectPlanPage(IPage<PurchasePlan> page,
                                       @Param("kw") String kw,
                                       @Param("status") Integer status,
                                       @Param("storeId") Long storeId);
}
