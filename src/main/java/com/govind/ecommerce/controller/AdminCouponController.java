package com.govind.ecommerce.controller;

import com.govind.ecommerce.model.Cart;
import com.govind.ecommerce.model.Coupon;
import com.govind.ecommerce.model.User;
import com.govind.ecommerce.service.CartService;
import com.govind.ecommerce.service.CouponService;
import com.govind.ecommerce.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/coupons")
public class AdminCouponController {

    private final CouponService couponService;
    private final UserService userService;
    private final CartService cartService;


    // =========================================================
    // APPLY / REMOVE COUPON
    // =========================================================

    @PostMapping("/apply")
    public ResponseEntity<Cart> applyCoupon(

            @RequestParam String apply,

            @RequestParam String code,

            @RequestParam double orderValue,

            @RequestHeader("Authorization") String jwt

    ) throws Exception {

        User user =
                userService.findUserByJwtToken(jwt);

        Cart cart;

        if (apply.equalsIgnoreCase("true")) {

            cart =
                    couponService.applyCoupon(
                            code,
                            orderValue,
                            user
                    );

        } else {

            cart =
                    couponService.removeCoupon(
                            code,
                            user
                    );
        }

        return ResponseEntity.ok(cart);
    }


    // =========================================================
    // ADMIN - CREATE COUPON
    // =========================================================

    @PostMapping("/admin/create")
    public ResponseEntity<Coupon> createCoupon(

            @RequestBody Coupon coupon

    ) throws Exception {

        Coupon createdCoupon =
                couponService.createCoupon(coupon);

        return ResponseEntity.ok(createdCoupon);
    }


    // =========================================================
    // ADMIN - DELETE COUPON
    // =========================================================

    @DeleteMapping("/admin/delete/{id}")
    public ResponseEntity<String> deleteCoupon(

            @PathVariable Long id

    ) throws Exception {

        couponService.deleteCoupon(id);

        return ResponseEntity.ok(
                "Coupon deleted successfully"
        );
    }


    // =========================================================
    // ADMIN - GET ALL COUPONS
    // =========================================================

    @GetMapping("/admin/all")
    public ResponseEntity<List<Coupon>> getAllCoupons() {

        List<Coupon> coupons =
                couponService.findAllCoupons();

        return ResponseEntity.ok(coupons);
    }
}