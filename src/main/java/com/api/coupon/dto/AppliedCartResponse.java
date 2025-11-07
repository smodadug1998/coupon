package com.api.coupon.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class AppliedCartResponse {
    private List<AppliedItem> items;
    private BigDecimal totalBefore;
    private BigDecimal totalDiscount;
    private BigDecimal totalAfter;
    @Data
    @AllArgsConstructor
    public static class AppliedItem {
        private String productId;
        private BigDecimal unitPrice;
        private int quantity;
        private BigDecimal discount;
        private BigDecimal totalAfterDiscount;
    }
}
