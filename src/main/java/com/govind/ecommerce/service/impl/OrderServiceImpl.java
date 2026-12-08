package com.govind.ecommerce.service.impl;

import com.govind.ecommerce.domain.OrderStatus;
import com.govind.ecommerce.domain.PaymentStatus;
import com.govind.ecommerce.model.Address;
import com.govind.ecommerce.model.Cart;
import com.govind.ecommerce.model.CartItem;
import com.govind.ecommerce.model.Coupon;
import com.govind.ecommerce.model.Order;
import com.govind.ecommerce.model.OrderItem;
import com.govind.ecommerce.model.PaymentDetails;
import com.govind.ecommerce.model.User;
import com.govind.ecommerce.repository.AddressRepository;
import com.govind.ecommerce.repository.CouponRepository;
import com.govind.ecommerce.repository.OrderItemRepository;
import com.govind.ecommerce.repository.OrderRepository;
import com.govind.ecommerce.repository.UserRepository;
import com.govind.ecommerce.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final AddressRepository addressRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;
    private final CouponRepository couponRepository;


    // =========================================================
    // CREATE ORDER
    // =========================================================

    @Override
    public Set<Order> createOrder(
            User user,
            Address shippingAddress,
            Cart cart
    ) {

        if (!user.getAddresses().contains(shippingAddress)) {
            user.getAddresses().add(shippingAddress);
        }

        Address address =
                addressRepository.save(shippingAddress);


        Map<Long, List<CartItem>> itemsBySeller =
                cart.getCartItem()
                        .stream()
                        .collect(
                                Collectors.groupingBy(
                                        item ->
                                                item.getProduct()
                                                        .getSeller()
                                                        .getId()
                                )
                        );


        Set<Order> orders =
                new HashSet<>();


        for (
                Map.Entry<Long, List<CartItem>> entry
                : itemsBySeller.entrySet()
        ) {

            Long sellerId =
                    entry.getKey();

            List<CartItem> cartItems =
                    entry.getValue();


            int totalMrpPrice =
                    cartItems
                            .stream()
                            .mapToInt(
                                    CartItem::getMrpPrice
                            )
                            .sum();


            int totalSellingPrice =
                    cartItems
                            .stream()
                            .mapToInt(
                                    CartItem::getSellingPrice
                            )
                            .sum();


            int totalItem =
                    cartItems
                            .stream()
                            .mapToInt(
                                    CartItem::getQuantity
                            )
                            .sum();


            Order createdOrder =
                    new Order();

            createdOrder.setUser(user);

            createdOrder.setSellerId(
                    sellerId
            );

            createdOrder.setTotalMrpPrice(
                    (double) totalMrpPrice
            );

            createdOrder.setTotalSellingPrice(
                    totalSellingPrice
            );

            createdOrder.setTotalItem(
                    totalItem
            );

            createdOrder.setShippingAddress(
                    address
            );

            createdOrder.setOrderStatus(
                    OrderStatus.PENDING
            );


            PaymentDetails paymentDetails =
                    new PaymentDetails();

            paymentDetails.setStatus(
                    PaymentStatus.PENDING
            );

            createdOrder.setPaymentDetails(
                    paymentDetails
            );


            Order savedOrder =
                    orderRepository.save(
                            createdOrder
                    );

            orders.add(savedOrder);


            List<OrderItem> orderItems =
                    new ArrayList<>();


            for (CartItem item : cartItems) {

                OrderItem orderItem =
                        new OrderItem();


                orderItem.setOrder(
                        savedOrder
                );


                orderItem.setProduct(
                        item.getProduct()
                );


                orderItem.setQuantity(
                        item.getQuantity()
                );


                orderItem.setSize(
                        item.getSize()
                );


                orderItem.setUserId(
                        item.getUserId()
                );


                orderItem.setSellingPrice(
                        item.getSellingPrice()
                );


                orderItem.setMrpPrice(
                        item.getMrpPrice()
                );


                OrderItem savedOrderItem =
                        orderItemRepository.save(
                                orderItem
                        );


                orderItems.add(
                        savedOrderItem
                );
            }


            savedOrder
                    .getOrderItems()
                    .addAll(orderItems);


            orderRepository.save(
                    savedOrder
            );
        }


        // =========================================================
        // MARK COUPON AS USED — only now, after the order actually
        // exists. This lets a user apply/remove/reapply a coupon
        // freely in the cart right up until checkout completes.
        // =========================================================
        if (cart.getCouponCode() != null && !cart.getCouponCode().isBlank()) {
            Coupon usedCoupon = couponRepository.findByCode(cart.getCouponCode());
            if (usedCoupon != null) {
                user.getUsedCoupons().add(usedCoupon);
                userRepository.save(user);
            }
        }


        return orders;
    }


    // =========================================================
    // FIND ORDER BY ID
    // =========================================================

    @Override
    public Order findOrderById(
            long id
    ) throws Exception {

        return orderRepository
                .findById(id)
                .orElseThrow(
                        () ->
                                new Exception(
                                        "order not found..."
                                )
                );
    }


    // =========================================================
    // USER ORDER HISTORY
    // =========================================================

    @Override
    public List<Order> userOrderHistory(
            Long userId
    ) {

        return orderRepository
                .findByUserId(userId);
    }


    // =========================================================
    // SELLER ORDER HISTORY
    // =========================================================

    @Override
    public List<Order> sellersOrder(
            Long sellerId
    ) {

        return orderRepository
                .findBySellerId(sellerId);
    }


    // =========================================================
    // UPDATE ORDER STATUS
    // =========================================================

    @Override
    public Order updateOrderStatus(
            Long orderId,
            OrderStatus orderStatus
    ) throws Exception {

        Order order =
                findOrderById(orderId);


        order.setOrderStatus(
                orderStatus
        );


        return orderRepository.save(
                order
        );
    }


    // =========================================================
    // CANCEL ORDER
    // =========================================================

    @Override
    public Order cancelOrder(
            Long orderId,
            User user
    ) throws Exception {

        Order order =
                findOrderById(
                        orderId
                );


        if (
                !user.getId()
                        .equals(
                                order.getUser().getId()
                        )
        ) {

            throw new Exception(
                    "you dont have access to this order"
            );
        }


        order.setOrderStatus(
                OrderStatus.CANCELLED
        );


        return orderRepository.save(
                order
        );
    }


    // =========================================================
    // GET ORDER ITEM BY ID
    // =========================================================

    @Override
    public OrderItem getOrderItemById(
            Long id
    ) throws Exception {

        return orderItemRepository
                .findById(id)
                .orElseThrow(
                        () ->
                                new Exception(
                                        "order item not exist"
                                )
                );
    }
}