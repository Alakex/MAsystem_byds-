package com.pharmacy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pharmacy.entity.DeliveryTrack;

import java.util.List;

public interface DeliveryTrackService extends IService<DeliveryTrack> {

    List<DeliveryTrack> listByDelivery(Long deliveryId);

    boolean add(Long deliveryId, Integer status, String location, String description);
}
