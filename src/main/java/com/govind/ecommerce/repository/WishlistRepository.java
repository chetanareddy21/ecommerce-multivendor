package com.govind.ecommerce.repository;

import com.govind.ecommerce.model.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WishlistRepository extends JpaRepository <Wishlist,Long>{
    Wishlist findByUserId(Long userId);


}
