package com.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 药品档案
 */
@Data
@TableName("drug")
public class Drug {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String drugCode;
    private String drugName;
    private Long categoryId;
    private Long supplierId;
    private String spec;
    private String unit;
    private String manufacturer;
    private String approvalNumber;
    private String barcode;
    private BigDecimal purchasePrice;
    private BigDecimal salePrice;
    private Integer shelfLife;
    private Integer status;
    private String description;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private String categoryName;

    @TableField(exist = false)
    private String supplierName;

    @TableField(exist = false)
    private Integer stockQuantity;
}
