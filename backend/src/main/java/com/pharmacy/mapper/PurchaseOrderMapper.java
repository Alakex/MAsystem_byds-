package com.pharmacy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.pharmacy.entity.PurchaseOrder;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface PurchaseOrderMapper extends BaseMapper<PurchaseOrder> {

    @Select("<script>" +
            "SELECT po.*, sp.supplier_name, s.store_name, u.real_name AS create_by_name " +
            "FROM purchase_order po " +
            "LEFT JOIN supplier sp ON po.supplier_id = sp.id " +
            "LEFT JOIN sys_store s ON po.store_id = s.id " +
            "LEFT JOIN sys_user u ON po.create_by = u.id " +
            "WHERE 1=1 " +
            "<if test='kw != null and kw != \"\"'> AND (po.order_no LIKE CONCAT('%',#{kw},'%') OR sp.supplier_name LIKE CONCAT('%',#{kw},'%')) </if>" +
            "<if test='status != null'> AND po.status = #{status} </if>" +
            "<if test='storeId != null'> AND po.store_id = #{storeId} </if>" +
            "ORDER BY po.id DESC" +
            "</script>")
    IPage<PurchaseOrder> selectPurchasePage(IPage<PurchaseOrder> page,
                                            @Param("kw") String kw,
                                            @Param("status") Integer status,
                                            @Param("storeId") Long storeId);
}
