package com.govind.ecommerce.service.impl;

import com.govind.ecommerce.domain.PaymentOrderStatus;
import com.govind.ecommerce.domain.PaymentStatus;
import com.govind.ecommerce.model.Order;
import com.govind.ecommerce.model.PaymentOrder;
import com.govind.ecommerce.model.User;
import com.govind.ecommerce.repository.OrderRepository;
import com.govind.ecommerce.repository.PaymentOrderRepository;
import com.govind.ecommerce.service.PaymentService;
import com.razorpay.Payment;
import com.razorpay.PaymentLink;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl
        implements PaymentService {

    private final PaymentOrderRepository paymentOrderRepository;

    private final OrderRepository orderRepository;


    @Value("${razorpay.key.id}")
    private String apiKey;

    @Value("${razorpay.key.secret}")
    private String apiSecret;

    @Value("${stripe.secret.key}")
    private String stripeSecretKey;

    @Value("${app.frontend-url}")
    private String frontendUrl;


    @Override
    public PaymentOrder createOrder(
            User user,
            Set<Order> orders
    ) {

        Long amount =
                orders.stream()
                        .mapToLong(
                                Order::getTotalSellingPrice
                        )
                        .sum();


        PaymentOrder paymentOrder =
                new PaymentOrder();

        paymentOrder.setAmount(amount);

        paymentOrder.setUser(user);

        paymentOrder.setOrders(orders);

        paymentOrder.setStatus(
                PaymentOrderStatus.PENDING
        );

        return paymentOrderRepository.save(
                paymentOrder
        );
    }


    @Override
    public PaymentOrder getPaymentOrderById(
            Long orderId
    ) throws Exception {

        return paymentOrderRepository
                .findById(orderId)
                .orElseThrow(
                        () -> new Exception(
                                "payment order not found"
                        )
                );
    }


    @Override
    public PaymentOrder getPaymentOrderByPaymentId(
            String paymentLinkId
    ) throws Exception {

        PaymentOrder paymentOrder =
                paymentOrderRepository
                        .findByPaymentLinkId(
                                paymentLinkId
                        );

        if (paymentOrder == null) {

            throw new Exception(
                    "payment order not found with provided payment link id"
            );
        }

        return paymentOrder;
    }


    @Override
    public Boolean ProceedPaymentOrder(
            PaymentOrder paymentOrder,
            String paymentId,
            String paymentLinkId
    ) throws RazorpayException {

        if (!paymentOrder.getStatus()
                .equals(PaymentOrderStatus.PENDING)) {

            return false;
        }


        RazorpayClient razorpayClient =
                new RazorpayClient(
                        apiKey,
                        apiSecret
                );


        Payment payment =
                razorpayClient.payments.fetch(
                        paymentId
                );


        String status =
                payment.get("status");


        if ("captured".equals(status)) {

            Set<Order> orders =
                    paymentOrder.getOrders();


            for (Order order : orders) {

                order.setPaymentStatus(
                        PaymentStatus.COMPLETED
                );

                orderRepository.save(order);
            }


            paymentOrder.setStatus(
                    PaymentOrderStatus.SUCCESS
            );

            paymentOrderRepository.save(
                    paymentOrder
            );


            return true;
        }


        paymentOrder.setStatus(
                PaymentOrderStatus.FAILED
        );

        paymentOrderRepository.save(
                paymentOrder
        );


        return false;
    }


    @Override
    public PaymentLink createRazorpayPaymentLink(
            User user,
            Long amount,
            Long orderId
    ) throws RazorpayException {

        amount = amount * 100;


        try {

            RazorpayClient razorpay =
                    new RazorpayClient(
                            apiKey,
                            apiSecret
                    );


            JSONObject paymentLinkRequest =
                    new JSONObject();


            paymentLinkRequest.put(
                    "amount",
                    amount
            );

            paymentLinkRequest.put(
                    "currency",
                    "INR"
            );


            JSONObject customer =
                    new JSONObject();


            customer.put(
                    "name",
                    user.getFullName()
            );

            customer.put(
                    "email",
                    user.getEmail()
            );


            paymentLinkRequest.put(
                    "customer",
                    customer
            );


            JSONObject notify =
                    new JSONObject();

            notify.put(
                    "email",
                    true
            );


            paymentLinkRequest.put(
                    "notify",
                    notify
            );


            paymentLinkRequest.put(
                    "callback_url",
                    frontendUrl + "/payment-success"
            );

            paymentLinkRequest.put(
                    "callback_method",
                    "get"
            );


            PaymentLink paymentLink =
                    razorpay.paymentLink.create(
                            paymentLinkRequest
                    );


            return paymentLink;


        } catch (Exception e) {

            System.out.println(
                    e.getMessage()
            );

            throw new RazorpayException(
                    e.getMessage()
            );
        }
    }


    @Override
    public String createStripePaymentLink(
            User user,
            Long amount,
            Long orderId
    ) throws StripeException {

        Stripe.apiKey =
                stripeSecretKey;


        SessionCreateParams params =
                SessionCreateParams.builder()

                        .addPaymentMethodType(
                                SessionCreateParams
                                        .PaymentMethodType
                                        .CARD
                        )

                        .setMode(
                                SessionCreateParams
                                        .Mode
                                        .PAYMENT
                        )

                        .setSuccessUrl(
                                frontendUrl + "/payment-success/"
                                        + orderId
                        )

                        .setCancelUrl(
                                frontendUrl + "/payment-cancel"
                        )

                        .addLineItem(
                                SessionCreateParams.LineItem
                                        .builder()

                                        .setQuantity(1L)

                                        .setPriceData(
                                                SessionCreateParams
                                                        .LineItem
                                                        .PriceData
                                                        .builder()

                                                        .setCurrency(
                                                                "usd"
                                                        )

                                                        .setUnitAmount(
                                                                amount * 100
                                                        )

                                                        .setProductData(
                                                                SessionCreateParams
                                                                        .LineItem
                                                                        .PriceData
                                                                        .ProductData
                                                                        .builder()
                                                                        .setName(
                                                                                "Zosh bazaar payment"
                                                                        )
                                                                        .build()
                                                        )

                                                        .build()
                                        )

                                        .build()
                        )

                        .build();


        Session session =
                Session.create(params);


        return session.getUrl();
    }
}