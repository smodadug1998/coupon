package com.api.coupon.controller;

import com.api.coupon.dto.ApplicableCouponDto;
import com.api.coupon.dto.AppliedCartResponse;
import com.api.coupon.dto.CartDto;
import com.api.coupon.model.Coupon;
import com.api.coupon.serviceImpl.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CouponController {
    private final CouponService couponService;

    @PostMapping("/coupons")
    public ResponseEntity<Coupon> createCoupon(@RequestBody Coupon coupon) {
        Coupon savedCoupon = couponService.save(coupon);
        return ResponseEntity.ok(savedCoupon);
    }

    @GetMapping("/coupons")
    public List<Coupon> getAllCoupons() {
        return couponService.findAll();
    }

    @GetMapping("/Coupons/{couponId}")
    public ResponseEntity<Coupon> geCouponById(@PathVariable Long couponId) {
        return couponService.findById(couponId).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/coupons/{couponId}")
    public ResponseEntity<Coupon> updateCoupon(@PathVariable Long couponId, @RequestBody Coupon coupon) {
        return couponService.findById(couponId).map(existing -> {
            coupon.setId(existing.getId());
            return ResponseEntity.ok(couponService.save(coupon));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/coupons/{couponId}")
    public ResponseEntity<Void> deleteCoupon(@PathVariable Long couponId) {
        couponService.delete(couponId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/applicable-coupons")
    public List<ApplicableCouponDto> applicableCoupons(@RequestBody CartDto cartDto) {
        return couponService.getApplicableCoupons(cartDto);
    }

    @PostMapping("/apply-coupon/{couponId}")
    public ResponseEntity<AppliedCartResponse> applyCoupon(@PathVariable Long couponId, @RequestBody CartDto cartDto) {
        try {
            AppliedCartResponse appliedCartResponse = couponService.applyCoupon(couponId, cartDto);
            return ResponseEntity.ok(appliedCartResponse);
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
