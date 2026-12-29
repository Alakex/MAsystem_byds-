package com.pharmacy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.pharmacy.entity.StockCheck;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface StockCheckMapper extends BaseMapper<StockCheck> {

    @Select("<script>" +
            "SELECT c.*, s.store_name, u.real_name AS create_by_name " +
            "FROM stock_check c " +
            "LEFT JOIN sys_store s ON c.store_id = s.id " +
            "LEFT JOIN sys_user u ON c.create_by = u.id " +
            "WHERE 1=1 " +
            "<if test='kw != null and kw != \"\"'> AND c.check_no LIKE CONCAT('%',#{kw},'%') </if>" +
            "<if test='storeId != null'> AND c.store_id = #{storeId} </if>" +
            "<if test='status != null'> AND c.status = #{status} </if>" +
            "ORDER BY c.id DESC" +
            "</script>")
    IPage<StockCheck> selectCheckPage(IPage<StockCheck> page,
                                       @Param("kw") String kw,
                                       @Param("storeId") Long storeId,
                                       @Param("status") Integer status);
}
