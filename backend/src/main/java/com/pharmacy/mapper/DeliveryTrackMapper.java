package com.pharmacy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pharmacy.entity.DeliveryTrack;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface DeliveryTrackMapper extends BaseMapper<DeliveryTrack> {

    @Select("SELECT t.*, u.real_name AS operator_name FROM delivery_track t " +
            "LEFT JOIN sys_user u ON t.operator_id = u.id " +
            "WHERE t.delivery_id = #{deliveryId} ORDER BY t.id ASC")
    List<DeliveryTrack> listByDelivery(@Param("deliveryId") Long deliveryId);
}
