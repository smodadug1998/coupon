package com.api.coupon.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class ApplicableCouponDto {
    private Long couponId;
    private String code;
    private Boolean applicable;
    private BigDecimal discount;
}
