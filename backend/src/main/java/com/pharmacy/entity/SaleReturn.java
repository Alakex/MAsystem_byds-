package com.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;

/**
 * 销售退货单
 */
@Data
@TableName("sale_return")
public class SaleReturn {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String returnNo;
    private Long orderId;
    private String orderNo;
    private Long storeId;
    private Long memberId;
    private BigDecimal totalAmount;
    private String reason;
    private Long operatorId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String storeName;
    @TableField(exist = false)
    private String memberName;
    @TableField(exist = false)
    private String operatorName;
    @TableField(exist = false)
    private List<SaleReturnItem> items;
}
