package com.govind.ecommerce.service;

import com.govind.ecommerce.domain.OrderStatus;
import com.govind.ecommerce.model.*;

import java.util.List;
import java.util.Set;

public interface OrderService {

    Set<Order> createOrder(
            User user,
            Address shippingAddress,
            Cart cart
    );

    Order findOrderById(long id) throws Exception;

    List<Order> userOrderHistory(Long userId);

    List<Order> sellersOrder(Long sellerId);

    Order updateOrderStatus(
            Long orderId,
            OrderStatus orderStatus
    ) throws Exception;

    Order cancelOrder(
            Long orderId,
            User user
    ) throws Exception;

    OrderItem getOrderItemById(
            Long id
    ) throws Exception;
}