package com.govind.ecommerce.repository;

import com.govind.ecommerce.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OrderItemRepository
        extends JpaRepository<OrderItem, Long> {

    @Query("""
        SELECT oi
        FROM OrderItem oi
        WHERE oi.order.sellerId = :sellerId
        ORDER BY oi.id DESC
    """)
    List<OrderItem> findBySellerId(
            @Param("sellerId") Long sellerId
    );
}