package com.govind.ecommerce.repository;

import com.govind.ecommerce.model.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CouponRepository extends JpaRepository<Coupon, Long> {

    Coupon findByCode(String code);

    boolean existsByCode(String code);
}