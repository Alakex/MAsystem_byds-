package com.pharmacy.dto;

import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * 创建采购单参数
 */
@Data
public class PurchaseOrderDTO {

    private Long supplierId;
    private Long storeId;
    private String remark;

    @NotEmpty(message = "采购明细不能为空")
    private List<Item> items;

    @Data
    public static class Item {
        @NotNull(message = "药品不能为空")
        private Long drugId;
        @NotNull(message = "数量不能为空")
        private Integer quantity;
        private BigDecimal purchasePrice;
    }
}
