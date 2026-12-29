package com.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 销售退货明细
 */
@Data
@TableName("sale_return_item")
public class SaleReturnItem {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long returnId;
    private Long drugId;
    private String batchNo;
    private Integer quantity;
    private BigDecimal salePrice;
    private BigDecimal amount;

    @TableField(exist = false)
    private String drugName;
    @TableField(exist = false)
    private String spec;
    @TableField(exist = false)
    private String unit;
}
