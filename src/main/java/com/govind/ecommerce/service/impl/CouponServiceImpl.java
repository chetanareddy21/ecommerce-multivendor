package com.govind.ecommerce.service.impl;

import com.govind.ecommerce.model.Cart;
import com.govind.ecommerce.model.Coupon;
import com.govind.ecommerce.model.User;
import com.govind.ecommerce.repository.CartRepository;
import com.govind.ecommerce.repository.CouponRepository;
import com.govind.ecommerce.repository.UserRepository;
import com.govind.ecommerce.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CouponRepository couponRepository;
    private final CartRepository cartRepository;
    private final UserRepository userRepository;


    // =========================================================
    // APPLY COUPON
    // =========================================================

    @Override
    public Cart applyCoupon(
            String code,
            double orderValue,
            User user
    ) throws Exception {

        Coupon coupon = couponRepository.findByCode(code);

        if (coupon == null) {
            throw new Exception("Coupon not found");
        }

        Cart cart = cartRepository.findByUserId(user.getId());

        if (cart == null) {
            throw new Exception("Cart not found");
        }

        if (user.getUsedCoupons().contains(coupon)) {
            throw new Exception("Coupon already used");
        }

        if (orderValue < coupon.getMinimumOrderValue()) {
            throw new Exception(
                    "Coupon is valid only for minimum order value of "
                            + coupon.getMinimumOrderValue()
            );
        }

        LocalDate today = LocalDate.now();

        if (!coupon.isActive()) {
            throw new Exception("Coupon is inactive");
        }

        if (coupon.getValidityStartDate() == null
                || coupon.getValidityEndDate() == null) {

            throw new Exception("Coupon validity dates are not configured");
        }

        if (today.isBefore(coupon.getValidityStartDate())
                || today.isAfter(coupon.getValidityEndDate())) {

            throw new Exception("Coupon is expired or not yet active");
        }


        double discountPrice =
                cart.getTotalSellingPrice()
                        * coupon.getDiscountPercentage()
                        / 100.0;


        int newSellingPrice =
                (int) Math.round(
                        cart.getTotalSellingPrice() - discountPrice
                );


        cart.setTotalSellingPrice(newSellingPrice);

        cart.setCouponCode(coupon.getCode());

        // NOTE: user.getUsedCoupons().add(coupon) and userRepository.save(user)
        // were removed from here — marking a coupon "used" now happens only in
        // OrderServiceImpl.createOrder(), after an order is actually placed.
        // This lets a user apply/remove/reapply a coupon freely in the cart
        // right up until checkout, instead of burning it on the first apply.

        return cartRepository.save(cart);
    }


    // =========================================================
    // REMOVE COUPON
    // =========================================================

    @Override
    public Cart removeCoupon(
            String code,
            User user
    ) throws Exception {

        Coupon coupon = couponRepository.findByCode(code);

        if (coupon == null) {
            throw new Exception("Coupon not found");
        }

        Cart cart = cartRepository.findByUserId(user.getId());

        if (cart == null) {
            throw new Exception("Cart not found");
        }


        double discountPrice =
                cart.getTotalSellingPrice()
                        * coupon.getDiscountPercentage()
                        / 100.0;


        int originalSellingPrice =
                (int) Math.round(
                        cart.getTotalSellingPrice() + discountPrice
                );


        cart.setTotalSellingPrice(originalSellingPrice);

        cart.setCouponCode(null);

        return cartRepository.save(cart);
    }


    // =========================================================
    // FIND COUPON BY ID
    // =========================================================

    @Override
    public Coupon findCouponById(Long id) throws Exception {

        return couponRepository.findById(id)
                .orElseThrow(
                        () -> new Exception("Coupon not found")
                );
    }


    // =========================================================
    // CREATE COUPON
    // =========================================================

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public Coupon createCoupon(Coupon coupon) throws Exception {

        if (coupon.getCode() == null
                || coupon.getCode().trim().isEmpty()) {

            throw new Exception("Coupon code is required");
        }

        if (couponRepository.existsByCode(coupon.getCode())) {

            throw new Exception("Coupon code already exists");
        }

        if (coupon.getDiscountPercentage() <= 0
                || coupon.getDiscountPercentage() > 100) {

            throw new Exception(
                    "Discount percentage must be between 1 and 100"
            );
        }

        if (coupon.getMinimumOrderValue() < 0) {

            throw new Exception(
                    "Minimum order value cannot be negative"
            );
        }

        if (coupon.getValidityStartDate() == null
                || coupon.getValidityEndDate() == null) {

            throw new Exception(
                    "Coupon validity dates are required"
            );
        }

        if (coupon.getValidityEndDate()
                .isBefore(coupon.getValidityStartDate())) {

            throw new Exception(
                    "End date cannot be before start date"
            );
        }

        coupon.setCode(
                coupon.getCode().trim().toUpperCase()
        );

        return couponRepository.save(coupon);
    }


    // =========================================================
    // GET ALL COUPONS
    // =========================================================

    @Override
    public List<Coupon> findAllCoupons() {

        return couponRepository.findAll();
    }


    // =========================================================
    // DELETE COUPON
    // =========================================================

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteCoupon(Long id) throws Exception {

        Coupon coupon = findCouponById(id);

        couponRepository.delete(coupon);
    }
}