package com.api.coupon.serviceImpl;

import com.api.coupon.dto.AppliedCartResponse;
import com.api.coupon.dto.CartDto;
import com.api.coupon.model.Coupon;
import com.api.coupon.service.CouponApplier;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class CartWiseApplier implements CouponApplier {
    @Override
    public BigDecimal computeDiscount(Coupon coupon, CartDto cart) {
        if(!isActive(coupon)) return BigDecimal.ZERO;
        BigDecimal total = cart.getItems().stream()
                .map(i -> i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if(coupon.getThreshold() != null && total.compareTo(coupon.getThreshold()) < 0) {
            return BigDecimal.ZERO;
        }
        if(coupon.getPercentage() != null)
            return total.multiply(coupon.getPercentage()).divide(BigDecimal.valueOf(100));
        else if (coupon.getAmount() != null)
            return coupon.getAmount().min(total);
        return BigDecimal.ZERO;
    }

    @Override
    public AppliedCartResponse applyCoupon(Coupon coupon, CartDto cart) {
        BigDecimal discount = computeDiscount(coupon, cart);
        AppliedCartResponse appliedCartResponse = new AppliedCartResponse();
        List<AppliedCartResponse.AppliedItem> appliedItems = new ArrayList<>();
        BigDecimal totalBefore = BigDecimal.ZERO;
        for (var item : cart.getItems()) {
            BigDecimal itemTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            totalBefore = totalBefore.add(itemTotal);
        }
        for (var item : cart.getItems()) {
            BigDecimal itemTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            BigDecimal itemDiscount = BigDecimal.ZERO;
            if (totalBefore.compareTo(itemTotal) > 0) {
                itemDiscount = itemTotal.multiply(discount).divide(totalBefore, 2, BigDecimal.ROUND_HALF_UP);
            }
            BigDecimal after = itemTotal.subtract(itemDiscount);
            appliedItems.add(new AppliedCartResponse.AppliedItem(item.getProductId(), item.getUnitPrice(),item.getQuantity(),itemDiscount, after));
        }
        appliedCartResponse.setItems(appliedItems);
        appliedCartResponse.setTotalBefore(totalBefore);
        appliedCartResponse.setTotalDiscount(discount);
        appliedCartResponse.setTotalAfter(totalBefore.subtract(discount));
        return appliedCartResponse;
    }

    private boolean isActive(Coupon coupon) {
        return coupon.isActive() && (coupon.getExpiryDate() != null || coupon.getExpiryDate().isAfter(LocalDate.now()) || coupon.getExpiryDate().isEqual(LocalDate.now()));
    }
}
