package com.govind.ecommerce.service;

import com.govind.ecommerce.model.Cart;
import com.govind.ecommerce.model.Coupon;
import com.govind.ecommerce.model.User;

import java.util.List;

public interface CouponService {

    Cart applyCoupon(
            String code,
            double orderValue,
            User user
    ) throws Exception;

    Cart removeCoupon(
            String code,
            User user
    ) throws Exception;

    Coupon findCouponById(Long id) throws Exception;

    Coupon createCoupon(Coupon coupon) throws Exception;

    List<Coupon> findAllCoupons();

    void deleteCoupon(Long id) throws Exception;
}