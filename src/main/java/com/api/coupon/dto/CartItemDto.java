package com.api.coupon.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CartItemDto {
    private String productId;
    private BigDecimal unitPrice;
    private int quantity;
}
