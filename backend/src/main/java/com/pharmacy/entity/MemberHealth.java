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
 * 会员健康档案
 */
@Data
@TableName("member_health")
public class MemberHealth {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long memberId;
    private BigDecimal height;
    private BigDecimal weight;
    private String bloodType;
    private String allergy;
    private String chronicDisease;
    private String medicationHistory;
    private String note;
    private LocalDate recordDate;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String memberName;
    @TableField(exist = false)
    private String memberNo;
}
