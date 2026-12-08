package com.govind.ecommerce.controller;

import com.govind.ecommerce.domain.AccountStatus;
import com.govind.ecommerce.domain.OrderStatus;
import com.govind.ecommerce.exceptions.SellerException;
import com.govind.ecommerce.model.Order;
import com.govind.ecommerce.model.Seller;
import com.govind.ecommerce.model.SellerReport;
import com.govind.ecommerce.model.VerificationCode;
import com.govind.ecommerce.repository.VerificationCodeRepository;
import com.govind.ecommerce.request.LoginRequest;
import com.govind.ecommerce.response.AuthResponse;
import com.govind.ecommerce.response.SellerDashboardResponse;
import com.govind.ecommerce.response.SellerTransactionResponse;
import com.govind.ecommerce.service.AuthService;
import com.govind.ecommerce.service.EmailService;
import com.govind.ecommerce.service.OrderService;
import com.govind.ecommerce.service.SellerReportService;
import com.govind.ecommerce.service.SellerService;
import com.govind.ecommerce.utils.OtpUtil;

import jakarta.mail.MessagingException;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/sellers")
public class SellerController {

    private final SellerService sellerService;
    private final VerificationCodeRepository verificationCodeRepository;
    private final AuthService authService;
    private final EmailService emailService;
    private final SellerReportService sellerReportService;
    private final OrderService orderService;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    // =========================================================
    // SELLER LOGIN
    // =========================================================

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> loginSeller(
            @RequestBody LoginRequest req
    ) throws Exception {

        String otp = req.getOtp();
        String email = req.getEmail();

        /*
         * Seller login uses seller_ prefix so that
         * CustomUserServiceImpl can identify the seller.
         */
        req.setEmail("seller_" + email);

        AuthResponse authResponse =
                authService.signing(req);

        return ResponseEntity.ok(authResponse);
    }


    // =========================================================
    // VERIFY SELLER EMAIL
    // =========================================================

    @PatchMapping("/verify/{otp}")
    public ResponseEntity<Seller> verifySellerEmail(
            @PathVariable String otp
    ) throws Exception {

        VerificationCode verificationCode =
                verificationCodeRepository.findByOtp(otp);

        if (
                verificationCode == null ||
                        !verificationCode.getOtp().equals(otp)
        ) {
            throw new Exception("Wrong OTP");
        }

        Seller seller =
                sellerService.verifyEmail(
                        verificationCode.getEmail(),
                        otp
                );

        return new ResponseEntity<>(
                seller,
                HttpStatus.OK
        );
    }


    // =========================================================
    // CREATE SELLER
    // =========================================================

    @PostMapping
    public ResponseEntity<Seller> createSeller(
            @RequestBody Seller seller
    ) throws Exception, MessagingException {

        Seller savedSeller =
                sellerService.createSeller(seller);

        // Generate OTP
        String otp =
                OtpUtil.generateOtp();

        // Create verification code
        VerificationCode verificationCode =
                new VerificationCode();

        verificationCode.setOtp(otp);

        verificationCode.setEmail(
                seller.getEmail()
        );

        verificationCodeRepository.save(
                verificationCode
        );

        // Send email
        String subject =
                "Zosh Bazar Email Verification Code";

        String text =
                "Welcome to Zosh Bazar, verify your account using this link: ";

        emailService.sendVerificationOtpEmail(
                seller.getEmail(),
                verificationCode.getOtp(),
                subject,
                text + frontendUrl + "/verify-seller"
        );

        return new ResponseEntity<>(
                savedSeller,
                HttpStatus.CREATED
        );
    }


    // =========================================================
    // GET SELLER BY ID
    // =========================================================

    @GetMapping("/{id}")
    public ResponseEntity<Seller> getSellerById(
            @PathVariable Long id
    ) throws SellerException {

        Seller seller =
                sellerService.getSellerById(id);

        return new ResponseEntity<>(
                seller,
                HttpStatus.OK
        );
    }


    // =========================================================
    // SELLER PROFILE
    // =========================================================

    @GetMapping("/profile")
    public ResponseEntity<Seller> getSellerByJwt(
            @RequestHeader("Authorization") String jwt
    ) throws Exception {

        Seller seller =
                sellerService.getSellerProfile(jwt);

        return new ResponseEntity<>(
                seller,
                HttpStatus.OK
        );
    }


    // =========================================================
    // SELLER DASHBOARD
    // =========================================================

    @GetMapping("/dashboard")
    public ResponseEntity<SellerDashboardResponse>
    getSellerDashboard(
            @RequestHeader("Authorization") String jwt
    ) throws Exception {

        SellerDashboardResponse dashboard =
                sellerService.getSellerDashboard(jwt);

        return ResponseEntity.ok(dashboard);
    }


    // =========================================================
    // SELLER ORDERS
    // =========================================================

    @GetMapping("/orders")
    public ResponseEntity<List<Order>> getSellerOrders(
            @RequestHeader("Authorization") String jwt
    ) throws Exception {

        List<Order> orders =
                sellerService.getSellerOrders(jwt);

        return ResponseEntity.ok(orders);
    }


    // =========================================================
    // UPDATE ORDER STATUS
    // =========================================================

    @PutMapping("/orders/{orderId}/status")
    public ResponseEntity<Order> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestHeader("Authorization") String jwt,
            @RequestBody Map<String, String> request
    ) throws Exception {

        // Get logged-in seller
        Seller seller =
                sellerService.getSellerProfile(jwt);

        // Get order
        Order order =
                orderService.findOrderById(orderId);

        // Make sure this order belongs to this seller
        if (!seller.getId().equals(order.getSellerId())) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .build();
        }

        // Get status from request body
        String statusValue =
                request.get("status");

        if (
                statusValue == null ||
                        statusValue.isBlank()
        ) {
            return ResponseEntity
                    .badRequest()
                    .build();
        }

        OrderStatus orderStatus;

        try {

            orderStatus =
                    OrderStatus.valueOf(
                            statusValue.toUpperCase()
                    );

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .build();
        }

        // Update status
        Order updatedOrder =
                orderService.updateOrderStatus(
                        orderId,
                        orderStatus
                );

        return ResponseEntity.ok(
                updatedOrder
        );
    }


    // =========================================================
    // SELLER TRANSACTIONS
    // =========================================================

    @GetMapping("/transactions")
    public ResponseEntity<List<SellerTransactionResponse>>
    getSellerTransactions(
            @RequestHeader("Authorization") String jwt
    ) throws Exception {

        List<SellerTransactionResponse> transactions =
                sellerService.getSellerTransactions(jwt);

        return ResponseEntity.ok(transactions);
    }


    // =========================================================
    // SELLER REPORT
    // =========================================================

    @GetMapping("/report")
    public ResponseEntity<SellerReport> getSellerReport(
            @RequestHeader("Authorization") String jwt
    ) throws Exception {

        Seller seller =
                sellerService.getSellerProfile(jwt);

        SellerReport report =
                sellerReportService.getSellerReport(seller);

        return new ResponseEntity<>(
                report,
                HttpStatus.OK
        );
    }


    // =========================================================
    // GET ALL SELLERS
    // =========================================================

    @GetMapping
    public ResponseEntity<List<Seller>> getAllSellers(
            @RequestParam(
                    required = false
            ) AccountStatus status
    ) {

        List<Seller> sellers =
                sellerService.getAllSellers(status);

        return ResponseEntity.ok(sellers);
    }


    // =========================================================
    // UPDATE SELLER
    // =========================================================

    @PatchMapping
    public ResponseEntity<Seller> updateSeller(
            @RequestHeader("Authorization") String jwt,
            @RequestBody Seller seller
    ) throws Exception {

        Seller profile =
                sellerService.getSellerProfile(jwt);

        Seller updatedSeller =
                sellerService.updateSeller(
                        profile.getId(),
                        seller
                );

        return ResponseEntity.ok(
                updatedSeller
        );
    }


    // =========================================================
    // UPDATE SELLER ACCOUNT STATUS
    // =========================================================

    @PatchMapping("/{id}/status")
    public ResponseEntity<Seller> updateSellerStatus(
            @PathVariable Long id,
            @RequestParam AccountStatus status
    ) throws Exception {

        Seller updatedSeller =
                sellerService.updateSellerAccountStatus(
                        id,
                        status
                );

        return ResponseEntity.ok(
                updatedSeller
        );
    }


    // =========================================================
    // DELETE SELLER
    // =========================================================

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSeller(
            @PathVariable Long id
    ) throws Exception {

        sellerService.deleteSeller(id);

        return ResponseEntity
                .noContent()
                .build();
    }
}