package com.pharmacy.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pharmacy.common.util.UserContext;
import com.pharmacy.entity.DeliveryTrack;
import com.pharmacy.mapper.DeliveryTrackMapper;
import com.pharmacy.service.DeliveryTrackService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeliveryTrackServiceImpl extends ServiceImpl<DeliveryTrackMapper, DeliveryTrack> implements DeliveryTrackService {

    @Resource
    private DeliveryTrackMapper trackMapper;

    @Override
    public List<DeliveryTrack> listByDelivery(Long deliveryId) {
        return trackMapper.listByDelivery(deliveryId);
    }

    @Override
    public boolean add(Long deliveryId, Integer status, String location, String description) {
        DeliveryTrack track = new DeliveryTrack();
        track.setDeliveryId(deliveryId);
        track.setStatus(status);
        track.setLocation(location);
        track.setDescription(description);
        track.setOperatorId(UserContext.getUserId());
        return save(track);
    }
}
