package com.api.coupon.service;

import com.api.coupon.dto.AppliedCartResponse;
import com.api.coupon.dto.CartDto;
import com.api.coupon.model.Coupon;

import java.math.BigDecimal;

public interface CouponApplier {

    BigDecimal computeDiscount(Coupon coupon, CartDto cart);

    AppliedCartResponse applyCoupon(Coupon coupon, CartDto cart);
}
