package com.pharmacy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pharmacy.entity.SaleReturnItem;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface SaleReturnItemMapper extends BaseMapper<SaleReturnItem> {

    @Select("SELECT IFNULL(SUM(i.quantity),0) FROM sale_return_item i " +
            "JOIN sale_return r ON i.return_id = r.id " +
            "WHERE r.order_id = #{orderId} AND i.drug_id = #{drugId}")
    int sumReturned(@Param("orderId") Long orderId, @Param("drugId") Long drugId);
}
