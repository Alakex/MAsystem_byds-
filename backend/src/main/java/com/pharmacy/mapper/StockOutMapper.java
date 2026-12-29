package com.pharmacy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.pharmacy.entity.StockOut;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface StockOutMapper extends BaseMapper<StockOut> {

    @Select("<script>" +
            "SELECT so.*, d.drug_name, d.spec, d.unit, s.store_name, u.real_name AS operator_name " +
            "FROM stock_out so " +
            "LEFT JOIN drug d ON so.drug_id = d.id " +
            "LEFT JOIN sys_store s ON so.store_id = s.id " +
            "LEFT JOIN sys_user u ON so.operator_id = u.id " +
            "WHERE 1=1 " +
            "<if test='kw != null and kw != \"\"'> AND (d.drug_name LIKE CONCAT('%',#{kw},'%') OR so.out_no LIKE CONCAT('%',#{kw},'%')) </if>" +
            "<if test='storeId != null'> AND so.store_id = #{storeId} </if>" +
            "<if test='outType != null'> AND so.out_type = #{outType} </if>" +
            "ORDER BY so.id DESC" +
            "</script>")
    IPage<StockOut> selectOutPage(IPage<StockOut> page,
                                  @Param("kw") String kw,
                                  @Param("storeId") Long storeId,
                                  @Param("outType") Integer outType);
}
