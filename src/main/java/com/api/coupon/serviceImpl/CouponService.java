package com.api.coupon.serviceImpl;

import com.api.coupon.Repository.CouponRepo;
import com.api.coupon.dto.ApplicableCouponDto;
import com.api.coupon.dto.AppliedCartResponse;
import com.api.coupon.dto.CartDto;
import com.api.coupon.enums.CouponType;
import com.api.coupon.model.Coupon;
import com.api.coupon.service.CouponApplier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class CouponService {

    private final CouponRepo repo;
    private final Map<CouponType, CouponApplier> applierMap = new HashMap<>();

    public CouponService(CouponRepo repo,
                         CartWiseApplier cartWiseApplier,
                         ProductWiseApplier productWiseApplier,
                         BxGyApplier bxGyApplier) {
        this.repo = repo;
        applierMap.put(CouponType.CART_WISE, cartWiseApplier);
        applierMap.put(CouponType.PRODUCT_WISE, productWiseApplier);
        applierMap.put(CouponType.BXGY, bxGyApplier);
    }

    public Coupon save(Coupon coupon) {
        return repo.save(coupon);
    }

    public List<Coupon> findAll() {
        return repo.findAll();
    }

    public Optional<Coupon> findById(Long id) {
        return repo.findById(id);
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }

    public List<ApplicableCouponDto> getApplicableCoupons(CartDto cart) {
        List<Coupon> coupons = repo.findAll();
        List<ApplicableCouponDto> out = new ArrayList<>();
        for (Coupon c : coupons) {
            CouponApplier applier = applierMap.get(c.getType());
            if (applier == null) {
                out.add(new ApplicableCouponDto(c.getId(), c.getCode(), false, BigDecimal.ZERO));
                continue;
            }
            BigDecimal discount = applier.computeDiscount(c, cart);
            boolean applicable = discount.compareTo(BigDecimal.ZERO) > 0;
            out.add(new ApplicableCouponDto(c.getId(), c.getCode(), applicable, discount));
        }
        return out;
    }

    public AppliedCartResponse applyCoupon(Long id, CartDto cart) {
        Coupon c = repo.findById(id).orElseThrow(() -> new NoSuchElementException("Coupon not found"));
        CouponApplier applier = applierMap.get(c.getType());
        if (applier == null) throw new IllegalStateException("No applier for coupon type " + c.getType());
        return applier.applyCoupon(c, cart);
    }
}
