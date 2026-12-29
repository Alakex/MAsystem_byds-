package com.pharmacy.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * 采购计划创建参数
 */
@Data
public class PurchasePlanDTO {

    private Long supplierId;
    private Long storeId;
    private LocalDate planDate;
    private String remark;
    private List<Item> items;

    @Data
    public static class Item {
        private Long drugId;
        private Integer quantity;
        private String remark;
    }
}
