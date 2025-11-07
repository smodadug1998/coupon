package com.api.coupon.serviceImpl;

import com.api.coupon.dto.AppliedCartResponse;
import com.api.coupon.dto.CartDto;
import com.api.coupon.model.Coupon;
import com.api.coupon.service.CouponApplier;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Component
public class ProductWiseApplier implements CouponApplier {
    @Override
    public BigDecimal computeDiscount(Coupon coupon, CartDto cart) {
        if (!isActive(coupon)) {
            return BigDecimal.ZERO;
        }
        Set<String> products = splitToSet(coupon.getProductIds());
        BigDecimal totalDiscount = BigDecimal.ZERO;
        for(var item : cart.getItems()) {
            if(products.contains(item.getProductId())) {
                BigDecimal itemTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                if(coupon.getPercentage() != null) {
                    totalDiscount = totalDiscount.add(itemTotal.multiply(coupon.getPercentage()).divide(BigDecimal.valueOf(100)));
                } else if (coupon.getAmount() != null) {
                    totalDiscount = totalDiscount.add(coupon.getAmount().min(itemTotal));
                }
            }
        }
        return totalDiscount;
    }

    @Override
    public AppliedCartResponse applyCoupon(Coupon coupon, CartDto cart) {
        BigDecimal totalBefore = BigDecimal.ZERO;
        List<AppliedCartResponse.AppliedItem> appliedItems = new ArrayList<>();
        Set<String> productIds = splitToSet(coupon.getProductIds());

        BigDecimal totalDiscount = BigDecimal.ZERO;
        for(var item : cart.getItems()) {
            BigDecimal itemTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            totalBefore = totalBefore.add(itemTotal);
            BigDecimal itemDiscount = BigDecimal.ZERO;
            if(productIds.contains(item.getProductId())) {
                if(coupon.getPercentage() != null) {
                    itemDiscount = itemTotal.multiply(coupon.getPercentage()).divide(BigDecimal.valueOf(100));
                } else if(coupon.getAmount() != null) {
                    itemDiscount = coupon.getAmount().min(itemTotal);
                }
            }
            totalDiscount = totalDiscount.add(itemDiscount);
            appliedItems.add(new AppliedCartResponse.AppliedItem(item.getProductId(), item.getUnitPrice(), item.getQuantity(), itemDiscount, itemTotal.subtract(itemDiscount)));
        }
        AppliedCartResponse appliedCartResponse = new AppliedCartResponse();

        return appliedCartResponse;
    }

    private Set<String> splitToSet(String csv) {
        if (csv == null || csv.isBlank()) return new HashSet<>();
        return new HashSet<>(Arrays.asList(csv.split(",")));
    }

    private boolean isActive(Coupon coupon) {
        return coupon.isActive() && (coupon.getExpiryDate() != null || coupon.getExpiryDate().isAfter(LocalDate.now()) || coupon.getExpiryDate().isEqual(LocalDate.now()));
    }
}
