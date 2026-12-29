package com.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 药品出库记录
 */
@Data
@TableName("stock_out")
public class StockOut {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String outNo;
    private Long drugId;
    private Long storeId;
    private String batchNo;
    private Integer quantity;
    private Integer outType;
    private String refNo;
    private Long operatorId;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String drugName;
    @TableField(exist = false)
    private String spec;
    @TableField(exist = false)
    private String unit;
    @TableField(exist = false)
    private String storeName;
    @TableField(exist = false)
    private String operatorName;
}
