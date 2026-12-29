package com.pharmacy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.pharmacy.entity.SaleReturn;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface SaleReturnMapper extends BaseMapper<SaleReturn> {

    @Select("<script>" +
            "SELECT r.*, s.store_name, m.name AS member_name, u.real_name AS operator_name " +
            "FROM sale_return r " +
            "LEFT JOIN sys_store s ON r.store_id = s.id " +
            "LEFT JOIN member m ON r.member_id = m.id " +
            "LEFT JOIN sys_user u ON r.operator_id = u.id " +
            "WHERE 1=1 " +
            "<if test='kw != null and kw != \"\"'> AND (r.return_no LIKE CONCAT('%',#{kw},'%') OR r.order_no LIKE CONCAT('%',#{kw},'%')) </if>" +
            "<if test='storeId != null'> AND r.store_id = #{storeId} </if>" +
            "ORDER BY r.id DESC" +
            "</script>")
    IPage<SaleReturn> selectReturnPage(IPage<SaleReturn> page,
                                        @Param("kw") String kw,
                                        @Param("storeId") Long storeId);
}
