package com.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 配送在途轨迹
 */
@Data
@TableName("delivery_track")
public class DeliveryTrack {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long deliveryId;
    private Integer status;
    private String location;
    private String description;
    private Long operatorId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String operatorName;
}
