package com.pharmacy.dto;

import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * 销售收银参数
 */
@Data
public class SaleOrderDTO {

    private Long storeId;
    private Long memberId;
    private String paymentMethod;

    @NotEmpty(message = "销售明细不能为空")
    private List<Item> items;

    @Data
    public static class Item {
        @NotNull(message = "药品不能为空")
        private Long drugId;
        @NotNull(message = "数量不能为空")
        private Integer quantity;
    }
}
