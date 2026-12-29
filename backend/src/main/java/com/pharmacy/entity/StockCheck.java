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
 * 库存盘点单
 */
@Data
@TableName("stock_check")
public class StockCheck {

    public static final int STATUS_CHECKING = 0;
    public static final int STATUS_CONFIRMED = 1;
    public static final int STATUS_CANCELED = 2;

    @TableId(type = IdType.AUTO)
    private Long id;
    private String checkNo;
    private Long storeId;
    private LocalDate checkDate;
    private Integer status;
    private String remark;
    private Long createBy;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    private LocalDateTime confirmTime;

    @TableField(exist = false)
    private String storeName;
    @TableField(exist = false)
    private String createByName;
    @TableField(exist = false)
    private List<StockCheckItem> items;
}
