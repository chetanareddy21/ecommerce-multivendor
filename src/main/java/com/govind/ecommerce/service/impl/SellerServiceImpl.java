package com.govind.ecommerce.service.impl;

import com.govind.ecommerce.config.JwtProvider;
import com.govind.ecommerce.domain.AccountStatus;
import com.govind.ecommerce.domain.USER_ROLE;
import com.govind.ecommerce.exceptions.SellerException;
import com.govind.ecommerce.model.Address;
import com.govind.ecommerce.model.Order;
import com.govind.ecommerce.model.Product;
import com.govind.ecommerce.model.Seller;
import com.govind.ecommerce.model.Transaction;
import com.govind.ecommerce.repository.AddressRepository;
import com.govind.ecommerce.repository.OrderRepository;
import com.govind.ecommerce.repository.ProductRepository;
import com.govind.ecommerce.repository.SellerRepository;
import com.govind.ecommerce.repository.TransactionRepository;
import com.govind.ecommerce.response.SellerDashboardResponse;
import com.govind.ecommerce.response.SellerTransactionResponse;
import com.govind.ecommerce.service.SellerService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SellerServiceImpl implements SellerService {

    private final SellerRepository sellerRepository;
    private final JwtProvider jwtProvider;
    private final PasswordEncoder passwordEncoder;
    private final AddressRepository addressRepository;

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final TransactionRepository transactionRepository;


    // =========================================================
    // GET SELLER PROFILE
    // =========================================================

    @Override
    public Seller getSellerProfile(String jwt)
            throws Exception {

        String email =
                jwtProvider.getEmailFromJwtToken(jwt);

        return getSellerByEmail(email);
    }


    // =========================================================
    // CREATE SELLER
    // =========================================================

    @Override
    public Seller createSeller(Seller seller)
            throws Exception {

        Seller sellerExists =
                sellerRepository.findByEmail(
                        seller.getEmail()
                );

        if (sellerExists != null) {

            throw new Exception(
                    "Seller already exists, use a different email"
            );
        }

        Address savedAddress =
                addressRepository.save(
                        seller.getPickupAddress()
                );

        Seller newSeller =
                new Seller();

        newSeller.setEmail(
                seller.getEmail()
        );

        newSeller.setPassword(
                passwordEncoder.encode(
                        seller.getPassword()
                )
        );

        newSeller.setSellerName(
                seller.getSellerName()
        );

        newSeller.setPickupAddress(
                savedAddress
        );

        newSeller.setGSTIN(
                seller.getGSTIN()
        );

        newSeller.setRole(
                USER_ROLE.ROLE_SELLER
        );

        newSeller.setMobile(
                seller.getMobile()
        );

        newSeller.setBankDetails(
                seller.getBankDetails()
        );

        newSeller.setBusinessDetails(
                seller.getBusinessDetails()
        );
        newSeller.setAccountStatus(AccountStatus.PENDING_VERIFICATION);

        return sellerRepository.save(newSeller);
    }


    // =========================================================
    // GET SELLER BY ID
    // =========================================================

    @Override
    public Seller getSellerById(Long id)
            throws SellerException {

        return sellerRepository
                .findById(id)
                .orElseThrow(
                        () -> new SellerException(
                                "Seller not found with id "
                                        + id
                        )
                );
    }


    // =========================================================
    // GET SELLER BY EMAIL
    // =========================================================

    @Override
    public Seller getSellerByEmail(String email)
            throws Exception {

        Seller seller =
                sellerRepository.findByEmail(email);

        if (seller == null) {

            throw new Exception(
                    "Seller not found"
            );
        }

        return seller;
    }


    // =========================================================
    // GET ALL SELLERS
    // =========================================================

    @Override
    public List<Seller> getAllSellers(
            AccountStatus status) {

        return sellerRepository
                .findByAccountStatus(status);
    }


    // =========================================================
    // UPDATE SELLER
    // =========================================================

    @Override
    public Seller updateSeller(
            Long id,
            Seller seller
    ) throws Exception {

        Seller existingSeller =
                getSellerById(id);


        if (seller.getSellerName() != null) {

            existingSeller.setSellerName(
                    seller.getSellerName()
            );
        }


        if (seller.getMobile() != null) {

            existingSeller.setMobile(
                    seller.getMobile()
            );
        }


        if (seller.getEmail() != null) {

            existingSeller.setEmail(
                    seller.getEmail()
            );
        }


        if (
                seller.getBusinessDetails() != null
                        &&
                        seller.getBusinessDetails()
                                .getBusinessName() != null
        ) {

            existingSeller
                    .getBusinessDetails()
                    .setBusinessName(
                            seller.getBusinessDetails()
                                    .getBusinessName()
                    );
        }


        if (
                seller.getBankDetails() != null
                        &&
                        seller.getBankDetails()
                                .getAccountHolderName() != null
                        &&
                        seller.getBankDetails()
                                .getIfscCode() != null
                        &&
                        seller.getBankDetails()
                                .getAccountNumber() != null
        ) {

            existingSeller
                    .getBankDetails()
                    .setAccountHolderName(
                            seller.getBankDetails()
                                    .getAccountHolderName()
                    );

            existingSeller
                    .getBankDetails()
                    .setAccountNumber(
                            seller.getBankDetails()
                                    .getAccountNumber()
                    );

            existingSeller
                    .getBankDetails()
                    .setIfscCode(
                            seller.getBankDetails()
                                    .getIfscCode()
                    );
        }


        if (
                seller.getPickupAddress() != null
                        &&
                        seller.getPickupAddress()
                                .getAddress() != null
                        &&
                        seller.getPickupAddress()
                                .getMobile() != null
                        &&
                        seller.getPickupAddress()
                                .getCity() != null
                        &&
                        seller.getPickupAddress()
                                .getState() != null
        ) {

            existingSeller
                    .getPickupAddress()
                    .setAddress(
                            seller.getPickupAddress()
                                    .getAddress()
                    );

            existingSeller
                    .getPickupAddress()
                    .setCity(
                            seller.getPickupAddress()
                                    .getCity()
                    );

            existingSeller
                    .getPickupAddress()
                    .setState(
                            seller.getPickupAddress()
                                    .getState()
                    );

            existingSeller
                    .getPickupAddress()
                    .setMobile(
                            seller.getPickupAddress()
                                    .getMobile()
                    );

            existingSeller
                    .getPickupAddress()
                    .setPinCode(
                            seller.getPickupAddress()
                                    .getPinCode()
                    );
        }


        if (seller.getGSTIN() != null) {

            existingSeller.setGSTIN(
                    seller.getGSTIN()
            );
        }


        return sellerRepository.save(
                existingSeller
        );
    }


    // =========================================================
    // DELETE SELLER
    // =========================================================

    @Override
    public void deleteSeller(Long id)
            throws Exception {

        Seller seller =
                getSellerById(id);

        sellerRepository.delete(seller);
    }


    // =========================================================
    // VERIFY EMAIL
    // =========================================================

    @Override
    public Seller verifyEmail(
            String email,
            String otp
    ) throws Exception {

        Seller seller =
                getSellerByEmail(email);

        seller.setEmailVerified(true);

        return sellerRepository.save(seller);
    }


    // =========================================================
    // UPDATE SELLER ACCOUNT STATUS
    // =========================================================

    @Override
    public Seller updateSellerAccountStatus(
            Long sellerId,
            AccountStatus status
    ) throws Exception {

        Seller seller =
                getSellerById(sellerId);

        seller.setAccountStatus(status);

        return sellerRepository.save(seller);
    }


    // =========================================================
    // SELLER DASHBOARD
    // =========================================================

    @Override
    public SellerDashboardResponse getSellerDashboard(
            String jwt
    ) throws Exception {

        Seller seller =
                getSellerProfile(jwt);

        Long sellerId =
                seller.getId();


        // -----------------------------------------------------
        // PRODUCTS
        // -----------------------------------------------------

        List<Product> products =
                productRepository.findBySellerId(
                        sellerId
                );

        Long totalProducts =
                (long) products.size();


        // -----------------------------------------------------
        // ORDERS
        // -----------------------------------------------------

        List<Order> orders =
                orderRepository.findBySellerId(
                        sellerId
                );

        Long totalOrders =
                (long) orders.size();


        // -----------------------------------------------------
        // TRANSACTIONS
        // -----------------------------------------------------

        List<Transaction> transactions =
                transactionRepository.findBySellerId(
                        sellerId
                );

        Long totalTransactions =
                (long) transactions.size();


        // -----------------------------------------------------
        // REVENUE
        // -----------------------------------------------------

        Double totalRevenue = 0.0;

        for (Order order : orders) {

            if (
                    order.getTotalSellingPrice()
                            != null
            ) {

                totalRevenue +=
                        order.getTotalSellingPrice();
            }
        }


        // -----------------------------------------------------
        // ORDER STATUS COUNTS
        // -----------------------------------------------------

        Long pendingOrders = 0L;
        Long confirmedOrders = 0L;
        Long shippedOrders = 0L;
        Long deliveredOrders = 0L;
        Long cancelledOrders = 0L;


        for (Order order : orders) {

            if (order.getOrderStatus() == null) {
                continue;
            }

            switch (
                    order.getOrderStatus().toString()
            ) {

                case "PENDING":
                    pendingOrders++;
                    break;

                case "CONFIRMED":
                    confirmedOrders++;
                    break;

                case "SHIPPED":
                    shippedOrders++;
                    break;

                case "DELIVERED":
                    deliveredOrders++;
                    break;

                case "CANCELLED":
                    cancelledOrders++;
                    break;

                default:
                    break;
            }
        }


        // -----------------------------------------------------
        // CREATE DASHBOARD RESPONSE
        // -----------------------------------------------------

        SellerDashboardResponse response =
                new SellerDashboardResponse();

        response.setTotalProducts(
                totalProducts
        );

        response.setTotalOrders(
                totalOrders
        );

        response.setTotalRevenue(
                totalRevenue
        );

        response.setTotalTransactions(
                totalTransactions
        );

        response.setPendingOrders(
                pendingOrders
        );

        response.setConfirmedOrders(
                confirmedOrders
        );

        response.setShippedOrders(
                shippedOrders
        );

        response.setDeliveredOrders(
                deliveredOrders
        );

        response.setCancelledOrders(
                cancelledOrders
        );


        // -----------------------------------------------------
        // RECENT ORDERS
        // -----------------------------------------------------

        List<SellerDashboardResponse.RecentOrder>
                recentOrders =
                orders.stream()
                        .limit(5)
                        .map(order -> {

                            String customerName =
                                    "Customer";

                            if (
                                    order.getUser() != null
                                            &&
                                            order.getUser()
                                                    .getFullName() != null
                            ) {

                                customerName =
                                        order.getUser()
                                                .getFullName();
                            }


                            String productName =
                                    "Product";

                            if (
                                    order.getOrderItems() != null
                                            &&
                                            !order.getOrderItems()
                                                    .isEmpty()
                            ) {

                                if (
                                        order.getOrderItems()
                                                .get(0)
                                                .getProduct() != null
                                ) {

                                    productName =
                                            order.getOrderItems()
                                                    .get(0)
                                                    .getProduct()
                                                    .getTitle();
                                }
                            }


                            Integer amount = 0;

                            if (
                                    order.getTotalSellingPrice()
                                            != null
                            ) {

                                amount =
                                        order.getTotalSellingPrice();
                            }


                            String status =
                                    "UNKNOWN";

                            if (
                                    order.getOrderStatus()
                                            != null
                            ) {

                                status =
                                        order.getOrderStatus()
                                                .toString();
                            }


                            return new SellerDashboardResponse
                                    .RecentOrder(
                                    order.getId(),
                                    customerName,
                                    productName,
                                    amount,
                                    status
                            );
                        })
                        .collect(
                                Collectors.toList()
                        );


        response.setRecentOrders(
                recentOrders
        );


        // -----------------------------------------------------
        // TOP PRODUCTS
        // -----------------------------------------------------

        List<SellerDashboardResponse.TopProduct>
                topProducts =
                products.stream()
                        .limit(5)
                        .map(product -> {

                            Long sold = 0L;

                            Integer revenue = 0;


                            for (Order order : orders) {

                                if (
                                        order.getOrderItems()
                                                == null
                                ) {
                                    continue;
                                }


                                for (
                                        var item :
                                        order.getOrderItems()
                                ) {

                                    if (
                                            item.getProduct()
                                                    != null
                                                    &&
                                                    item.getProduct()
                                                            .getId()
                                                            .equals(
                                                                    product.getId()
                                                            )
                                    ) {

                                        sold +=
                                                (long)
                                                        item.getQuantity();


                                        if (
                                                item.getSellingPrice()
                                                        != null
                                        ) {

                                            revenue +=
                                                    item.getSellingPrice()
                                                            *
                                                            item.getQuantity();
                                        }
                                    }
                                }
                            }


                            return new SellerDashboardResponse
                                    .TopProduct(
                                    product.getId(),
                                    product.getTitle(),
                                    sold,
                                    revenue
                            );
                        })
                        .sorted(
                                (a, b) ->
                                        Long.compare(
                                                b.getSold(),
                                                a.getSold()
                                        )
                        )
                        .collect(
                                Collectors.toList()
                        );


        response.setTopProducts(
                topProducts
        );


        return response;
    }


    // =========================================================
    // SELLER ORDERS
    // =========================================================

    @Override
    public List<Order> getSellerOrders(
            String jwt
    ) throws Exception {

        Seller seller =
                getSellerProfile(jwt);

        return orderRepository.findBySellerId(
                seller.getId()
        );
    }


    // =========================================================
    // SELLER TRANSACTIONS
    // =========================================================

    @Override
    public List<SellerTransactionResponse>
    getSellerTransactions(
            String jwt
    ) throws Exception {

        Seller seller =
                getSellerProfile(jwt);


        List<Transaction> transactions =
                transactionRepository.findBySellerId(
                        seller.getId()
                );


        return transactions
                .stream()
                .map(transaction -> {

                    String customerName = null;

                    String customerEmail = null;


                    if (
                            transaction.getCustomer()
                                    != null
                    ) {

                        customerName =
                                transaction.getCustomer()
                                        .getFullName();

                        customerEmail =
                                transaction.getCustomer()
                                        .getEmail();
                    }


                    Long orderId = null;

                    String orderNumber = null;

                    Integer amount = 0;


                    if (
                            transaction.getOrder()
                                    != null
                    ) {

                        orderId =
                                transaction.getOrder()
                                        .getId();

                        orderNumber =
                                transaction.getOrder()
                                        .getOrderId();


                        if (
                                transaction.getOrder()
                                        .getTotalSellingPrice()
                                        != null
                        ) {

                            amount =
                                    transaction.getOrder()
                                            .getTotalSellingPrice();
                        }
                    }


                    return new SellerTransactionResponse(
                            transaction.getId(),
                            transaction.getDate(),
                            customerName,
                            customerEmail,
                            orderId,
                            orderNumber,
                            amount
                    );

                })
                .collect(
                        Collectors.toList()
                );
    }
}