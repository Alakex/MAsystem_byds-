package com.pharmacy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.pharmacy.entity.StockIn;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface StockInMapper extends BaseMapper<StockIn> {

    @Select("<script>" +
            "SELECT si.*, d.drug_name, d.spec, d.unit, s.store_name, u.real_name AS operator_name " +
            "FROM stock_in si " +
            "LEFT JOIN drug d ON si.drug_id = d.id " +
            "LEFT JOIN sys_store s ON si.store_id = s.id " +
            "LEFT JOIN sys_user u ON si.operator_id = u.id " +
            "WHERE 1=1 " +
            "<if test='kw != null and kw != \"\"'> AND (d.drug_name LIKE CONCAT('%',#{kw},'%') OR si.in_no LIKE CONCAT('%',#{kw},'%')) </if>" +
            "<if test='storeId != null'> AND si.store_id = #{storeId} </if>" +
            "ORDER BY si.id DESC" +
            "</script>")
    IPage<StockIn> selectStockInPage(IPage<StockIn> page,
                                     @Param("kw") String kw,
                                     @Param("storeId") Long storeId);
}
