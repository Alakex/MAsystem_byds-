package com.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 库存盘点明细
 */
@Data
@TableName("stock_check_item")
public class StockCheckItem {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long checkId;
    private Long stockId;
    private Long drugId;
    private String batchNo;
    private Integer systemQty;
    private Integer actualQty;
    private Integer diffQty;
    private String remark;

    @TableField(exist = false)
    private String drugName;
    @TableField(exist = false)
    private String spec;
    @TableField(exist = false)
    private String unit;
}
