package com.api.coupon.model;

import com.api.coupon.enums.CouponType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "coupons")
public class Coupon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CouponType type;

    // Generic fields used depending on type
    private BigDecimal percentage; // discount percentage e.g., 10 for 10%
    private BigDecimal amount; // flat amount off

    // cart-wise
    private BigDecimal threshold; // min cart total

    // product-wise: comma separated product ids (simple approach)
    private String productIds;

    // bxgy specifics
    private String buyProductIds; // comma separated product ids to consider for buy
    private Integer buyQuantity; // X
    private String getProductIds; // comma separated product ids to consider for get
    private Integer getQuantity; // Y
    private Integer repetitionLimit; // how many times this rule can repeat

    // shared
    private boolean active = true;
    private LocalDate expiryDate;
}
