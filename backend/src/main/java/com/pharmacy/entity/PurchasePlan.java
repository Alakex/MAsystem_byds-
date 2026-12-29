package com.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 采购计划
 */
@Data
@TableName("purchase_plan")
public class PurchasePlan {

    public static final int STATUS_DRAFT = 0;
    public static final int STATUS_SUBMITTED = 1;
    public static final int STATUS_CONVERTED = 2;
    public static final int STATUS_CANCELED = 3;

    @TableId(type = IdType.AUTO)
    private Long id;
    private String planNo;
    private Long supplierId;
    private Long storeId;
    private LocalDate planDate;
    private Integer status;
    private String remark;
    private Long createBy;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String supplierName;
    @TableField(exist = false)
    private String storeName;
    @TableField(exist = false)
    private String createByName;
    @TableField(exist = false)
    private List<PurchasePlanItem> items;
}
