package com.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 费用报销
 */
@Data
@TableName("expense_record")
public class ExpenseRecord {

    public static final int STATUS_PENDING = 0;
    public static final int STATUS_APPROVED = 1;
    public static final int STATUS_REJECTED = 2;
    public static final int STATUS_PAID = 3;

    @TableId(type = IdType.AUTO)
    private Long id;
    private String expenseNo;
    private String expenseType;
    private Long storeId;
    private BigDecimal amount;
    private LocalDate expenseDate;
    private String description;
    private Integer status;
    private Long approveBy;
    private LocalDateTime approveTime;
    private Long operatorId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String storeName;
    @TableField(exist = false)
    private String operatorName;
    @TableField(exist = false)
    private String approveByName;
}
