package com.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 采购计划明细
 */
@Data
@TableName("purchase_plan_item")
public class PurchasePlanItem {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long planId;
    private Long drugId;
    private Integer quantity;
    private String remark;

    @TableField(exist = false)
    private String drugName;
    @TableField(exist = false)
    private String spec;
    @TableField(exist = false)
    private String unit;
}
