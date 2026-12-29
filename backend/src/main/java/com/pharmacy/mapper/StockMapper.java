package com.pharmacy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.pharmacy.entity.Stock;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface StockMapper extends BaseMapper<Stock> {

    @Select("<script>" +
            "SELECT st.*, d.drug_name, d.drug_code, d.spec, d.unit, s.store_name, " +
            "CASE WHEN st.expiry_date &lt; CURDATE() THEN 2 " +
            "WHEN st.expiry_date &lt;= DATE_ADD(CURDATE(), INTERVAL 90 DAY) THEN 1 ELSE 0 END AS expiry_status " +
            "FROM stock st " +
            "JOIN drug d ON st.drug_id = d.id " +
            "JOIN sys_store s ON st.store_id = s.id " +
            "WHERE 1=1 " +
            "<if test='kw != null and kw != \"\"'> AND (d.drug_name LIKE CONCAT('%',#{kw},'%') OR d.drug_code LIKE CONCAT('%',#{kw},'%')) </if>" +
            "<if test='storeId != null'> AND st.store_id = #{storeId} </if>" +
            "<if test='expiryStatus != null and expiryStatus == 1'> AND st.expiry_date &gt;= CURDATE() AND st.expiry_date &lt;= DATE_ADD(CURDATE(), INTERVAL 90 DAY) </if>" +
            "<if test='expiryStatus != null and expiryStatus == 2'> AND st.expiry_date &lt; CURDATE() </if>" +
            "<if test='warningOnly != null and warningOnly'> AND st.quantity &lt;= st.warning_quantity </if>" +
            "ORDER BY st.id DESC" +
            "</script>")
    IPage<Stock> selectStockPage(IPage<Stock> page,
                                 @Param("kw") String kw,
                                 @Param("storeId") Long storeId,
                                 @Param("expiryStatus") Integer expiryStatus,
                                 @Param("warningOnly") Boolean warningOnly);
}
