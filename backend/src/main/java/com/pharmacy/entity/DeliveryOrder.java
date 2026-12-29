package com.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 配送/调拨单
 */
@Data
@TableName("delivery_order")
public class DeliveryOrder {

    public static final int TYPE_TRANSFER = 1;
    public static final int TYPE_DELIVERY = 2;

    public static final int STATUS_PLAN = 0;
    public static final int STATUS_OUT = 1;
    public static final int STATUS_RECEIVED = 2;
    public static final int STATUS_CANCELED = 3;

    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Integer type;
    private Long fromStoreId;
    private Long toStoreId;
    private Long drugId;
    private String batchNo;
    private Integer quantity;
    private Integer status;
    private LocalDate planDate;
    private LocalDateTime outTime;
    private LocalDateTime receiveTime;
    private Long createBy;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String fromStoreName;
    @TableField(exist = false)
    private String toStoreName;
    @TableField(exist = false)
    private String drugName;
    @TableField(exist = false)
    private String spec;
    @TableField(exist = false)
    private String unit;
    @TableField(exist = false)
    private String createByName;
}
