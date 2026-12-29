package com.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 门店
 */
@Data
@TableName("sys_store")
public class Store {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String storeName;
    private String storeCode;
    private String address;
    private String phone;
    private String manager;
    /** 类型 1门店 2总仓库 */
    private Integer storeType;
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
