package com.api.coupon.serviceImpl;

import com.api.coupon.dto.AppliedCartResponse;
import com.api.coupon.dto.CartDto;
import com.api.coupon.model.Coupon;
import com.api.coupon.service.CouponApplier;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class BxGyApplier implements CouponApplier {

    @Override
    public BigDecimal computeDiscount(Coupon coupon, CartDto cart) {
        if (!isActive(coupon)) return BigDecimal.ZERO;
        // Count how many items from buyProductIds are in the cart (sum quantities)
        Set<String> buySet = splitToSet(coupon.getBuyProductIds());
        Set<String> getSet = splitToSet(coupon.getGetProductIds());
        int totalBuyQty = 0;
        Map<String, Integer> getProductQtyMap = new HashMap<>();
        for (var it : cart.getItems()) {
            if (buySet.contains(it.getProductId())) totalBuyQty += it.getQuantity();
            if (getSet.contains(it.getProductId())) getProductQtyMap.put(it.getProductId(), it.getQuantity());
        }
        if (coupon.getBuyQuantity() == null || coupon.getGetQuantity() == null) return BigDecimal.ZERO;
        int timesPossible = totalBuyQty / coupon.getBuyQuantity();
        if (timesPossible <= 0) return BigDecimal.ZERO;
        if (coupon.getRepetitionLimit() != null) timesPossible = Math.min(timesPossible, coupon.getRepetitionLimit());
        // Now for 'get' we can give free items up to timesPossible * getQuantity but limited by actual number present
        int freeNeeded = timesPossible * coupon.getGetQuantity();
        if (freeNeeded <= 0) return BigDecimal.ZERO;
        // select cheapest eligible 'get' items from cart to give free (greedy)
        List<Map.Entry<String, Integer>> getEntries = new ArrayList<>(getProductQtyMap.entrySet());
        if (getEntries.isEmpty()) return BigDecimal.ZERO;
        // create productId -> unitPrice map
        Map<String, BigDecimal> priceMap = cart.getItems().stream().collect(Collectors.toMap(i->i.getProductId(), i->i.getUnitPrice()));
        // Build list of (productId, unitPrice) repeated by qty
        List<BigDecimal> candidatePrices = new ArrayList<>();
        for (var e : getEntries) {
            String pid = e.getKey();
            int qty = e.getValue();
            BigDecimal p = priceMap.get(pid);
            for (int i=0;i<qty;i++) candidatePrices.add(p);
        }
        candidatePrices.sort(Comparator.naturalOrder());
        // take up to freeNeeded smallest
        BigDecimal discount = BigDecimal.ZERO;
        for (int i=0;i<Math.min(freeNeeded, candidatePrices.size()); i++) discount = discount.add(candidatePrices.get(i));
        return discount;
    }

    @Override
    public AppliedCartResponse applyCoupon(Coupon coupon, CartDto cart) {
        BigDecimal discount = computeDiscount(coupon, cart);
        // Represent applied items: reduce price of selected get items to zero (we select cheapest ones)
        // Implement a simple selection similar to computeDiscount
        Set<String> getSet = splitToSet(coupon.getGetProductIds());
        Map<String, List<Integer>> occupancy = new HashMap<>();
        Map<String, BigDecimal> priceMap = cart.getItems().stream().collect(Collectors.toMap(i->i.getProductId(), i->i.getUnitPrice()));
        // Build list of entries (productId, unitPrice) repeated
        List<Map.Entry<String, BigDecimal>> getCandidates = new ArrayList<>();
        for (var it : cart.getItems()) {
            if (getSet.contains(it.getProductId())) {
                for (int q =0; q< it.getQuantity(); q++) {
                    getCandidates.add(Map.entry(it.getProductId(), it.getUnitPrice()));
                }
            }
        }
        getCandidates.sort(Comparator.comparing(Map.Entry::getValue)); // cheapest first
        // decide how many free items
        int freeNeeded = 0;
        {
            Set<String> buySet = splitToSet(coupon.getBuyProductIds());
            int totalBuyQty = cart.getItems().stream().filter(i-> buySet.contains(i.getProductId())).mapToInt(i->i.getQuantity()).sum();
            if (coupon.getBuyQuantity()==null || coupon.getGetQuantity()==null) freeNeeded=0;
            else {
                int timesPossible = totalBuyQty / coupon.getBuyQuantity();
                if (coupon.getRepetitionLimit()!=null) timesPossible = Math.min(timesPossible, coupon.getRepetitionLimit());
                freeNeeded = timesPossible * coupon.getGetQuantity();
            }
        }
        // Mark first freeNeeded candidates as free
        Set<Integer> freeIndices = new HashSet<>();
        for (int i=0;i<Math.min(freeNeeded, getCandidates.size());i++) freeIndices.add(i);
        // Build applied items summary: for each productId compute discount total for that product
        Map<String, Integer> freeCountPerProduct = new HashMap<>();
        for (int idx: freeIndices) {
            String pid = getCandidates.get(idx).getKey();
            freeCountPerProduct.put(pid, freeCountPerProduct.getOrDefault(pid,0)+1);
        }
        List<AppliedCartResponse.AppliedItem> out = new ArrayList<>();
        BigDecimal totalBefore = BigDecimal.ZERO;
        BigDecimal totalDiscount = BigDecimal.ZERO;
        for (var it : cart.getItems()) {
            BigDecimal itemTotal = it.getUnitPrice().multiply(BigDecimal.valueOf(it.getQuantity()));
            totalBefore = totalBefore.add(itemTotal);
            int freeCnt = freeCountPerProduct.getOrDefault(it.getProductId(), 0);
            BigDecimal itemDisc = it.getUnitPrice().multiply(BigDecimal.valueOf(freeCnt));
            totalDiscount = totalDiscount.add(itemDisc);
            out.add(new AppliedCartResponse.AppliedItem(it.getProductId(), it.getUnitPrice(), it.getQuantity(), itemDisc, itemTotal.subtract(itemDisc)));
        }
        AppliedCartResponse r = new AppliedCartResponse();
        r.setItems(out);
        r.setTotalBefore(totalBefore);
        r.setTotalDiscount(totalDiscount);
        r.setTotalAfter(totalBefore.subtract(totalDiscount));
        return r;
    }

    private Set<String> splitToSet(String csv) {
        if (csv==null || csv.isBlank()) return new HashSet<>();
        return Arrays.stream(csv.split(",")).collect(Collectors.toSet());
    }

    private boolean isActive(Coupon c) {
        return c.isActive() && (c.getExpiryDate() == null || c.getExpiryDate().isAfter(LocalDate.now()) || c.getExpiryDate().isEqual(LocalDate.now()));
    }
}
