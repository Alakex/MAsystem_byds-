package com.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 收付款记录
 */
@Data
@TableName("payment_record")
public class PaymentRecord {

    public static final int TYPE_PAY = 1;
    public static final int TYPE_RECEIVE = 2;

    @TableId(type = IdType.AUTO)
    private Long id;
    private String paymentNo;
    private Integer type;
    private Integer bizType;
    private Long bizId;
    private String bizNo;
    private BigDecimal amount;
    private String payMethod;
    private Integer status;
    private String remark;
    private Long operatorId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String operatorName;
}
