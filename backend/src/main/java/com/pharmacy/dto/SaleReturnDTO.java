package com.pharmacy.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 销售退货创建参数
 */
@Data
public class SaleReturnDTO {

    private Long orderId;
    private String reason;
    private List<Item> items;

    @Data
    public static class Item {
        private Long drugId;
        private Integer quantity;
        private BigDecimal salePrice;
    }
}
