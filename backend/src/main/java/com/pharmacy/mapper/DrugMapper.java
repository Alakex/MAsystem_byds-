package com.pharmacy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.pharmacy.entity.Drug;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface DrugMapper extends BaseMapper<Drug> {

    @Select("<script>" +
            "SELECT d.*, c.category_name, s.supplier_name, " +
            "(SELECT IFNULL(SUM(st.quantity),0) FROM stock st WHERE st.drug_id = d.id) AS stock_quantity " +
            "FROM drug d " +
            "LEFT JOIN drug_category c ON d.category_id = c.id " +
            "LEFT JOIN supplier s ON d.supplier_id = s.id " +
            "WHERE d.deleted = 0 " +
            "<if test='kw != null and kw != \"\"'> AND (d.drug_name LIKE CONCAT('%',#{kw},'%') OR d.drug_code LIKE CONCAT('%',#{kw},'%') OR d.barcode LIKE CONCAT('%',#{kw},'%')) </if>" +
            "<if test='categoryId != null'> AND d.category_id = #{categoryId} </if>" +
            "<if test='status != null'> AND d.status = #{status} </if>" +
            "ORDER BY d.id DESC" +
            "</script>")
    IPage<Drug> selectDrugPage(IPage<Drug> page,
                               @Param("kw") String kw,
                               @Param("categoryId") Long categoryId,
                               @Param("status") Integer status);
}
