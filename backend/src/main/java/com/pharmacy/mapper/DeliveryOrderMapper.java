package com.pharmacy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.pharmacy.entity.DeliveryOrder;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface DeliveryOrderMapper extends BaseMapper<DeliveryOrder> {

    @Select("<script>" +
            "SELECT dl.*, f.store_name AS from_store_name, t.store_name AS to_store_name, " +
            "dg.drug_name, dg.spec, dg.unit, u.real_name AS create_by_name " +
            "FROM delivery_order dl " +
            "LEFT JOIN sys_store f ON dl.from_store_id = f.id " +
            "LEFT JOIN sys_store t ON dl.to_store_id = t.id " +
            "LEFT JOIN drug dg ON dl.drug_id = dg.id " +
            "LEFT JOIN sys_user u ON dl.create_by = u.id " +
            "WHERE 1=1 " +
            "<if test='type != null'> AND dl.type = #{type} </if>" +
            "<if test='status != null'> AND dl.status = #{status} </if>" +
            "<if test='kw != null and kw != \"\"'> AND (dl.order_no LIKE CONCAT('%',#{kw},'%') OR dg.drug_name LIKE CONCAT('%',#{kw},'%')) </if>" +
            "<if test='storeId != null'> AND (dl.from_store_id = #{storeId} OR dl.to_store_id = #{storeId}) </if>" +
            "ORDER BY dl.id DESC" +
            "</script>")
    IPage<DeliveryOrder> selectDeliveryPage(IPage<DeliveryOrder> page,
                                            @Param("type") Integer type,
                                            @Param("status") Integer status,
                                            @Param("kw") String kw,
                                            @Param("storeId") Long storeId);
}
