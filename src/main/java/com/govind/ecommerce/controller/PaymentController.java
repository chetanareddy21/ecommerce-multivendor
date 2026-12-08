package com.govind.ecommerce.controller;

import com.govind.ecommerce.model.Order;
import com.govind.ecommerce.model.PaymentOrder;
import com.govind.ecommerce.model.Seller;
import com.govind.ecommerce.model.SellerReport;
import com.govind.ecommerce.model.User;
import com.govind.ecommerce.response.ApiResponse;
import com.govind.ecommerce.service.OrderService;
import com.govind.ecommerce.service.PaymentService;
import com.govind.ecommerce.service.SellerReportService;
import com.govind.ecommerce.service.SellerService;
import com.govind.ecommerce.service.TransactionService;
import com.govind.ecommerce.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/payment")
public class PaymentController {

    private final PaymentService paymentService;
    private final UserService userService;
    private final SellerService sellerService;
    private final SellerReportService sellerReportService;
    private final OrderService orderService;
    private final TransactionService transactionService;

    @GetMapping("/{paymentId}")
    public ResponseEntity<ApiResponse> paymentSuccessHandler(
            @PathVariable String paymentId,
            @RequestParam String paymentLinkId,
            @RequestHeader("Authorization") String jwt
    ) throws Exception {

        // Get logged-in user
        User user = userService.findUserByJwtToken(jwt);

        // Get payment order using payment link ID
        PaymentOrder paymentOrder =
                paymentService.getPaymentOrderByPaymentId(
                        paymentLinkId
                );

        // Verify payment with Razorpay
        boolean paymentSuccess =
                paymentService.ProceedPaymentOrder(
                        paymentOrder,
                        paymentId,
                        paymentLinkId
                );

        /*
         * Only create transactions and update seller
         * reports after successful payment.
         */
        if (paymentSuccess) {

            for (Order order : paymentOrder.getOrders()) {

                /*
                 * ==========================================
                 * CREATE TRANSACTION
                 * ==========================================
                 */
                transactionService.createTransaction(order);

                /*
                 * ==========================================
                 * GET SELLER
                 * ==========================================
                 */
                Seller seller =
                        sellerService.getSellerById(
                                order.getSellerId()
                        );

                /*
                 * ==========================================
                 * GET SELLER REPORT
                 * ==========================================
                 */
                SellerReport report =
                        sellerReportService.getSellerReport(
                                seller
                        );

                /*
                 * ==========================================
                 * TOTAL ORDERS
                 * ==========================================
                 */
                report.setTotalOrders(
                        report.getTotalOrders() + 1
                );

                /*
                 * ==========================================
                 * TOTAL EARNINGS
                 *
                 * IMPORTANT:
                 * Use + instead of *
                 * ==========================================
                 */
                report.setTotalEarnings(
                        report.getTotalEarnings()
                                + order.getTotalSellingPrice()
                );

                /*
                 * ==========================================
                 * TOTAL SALES
                 * ==========================================
                 */
                report.setTotalSales(
                        report.getTotalSales()
                                + order.getOrderItems().size()
                );

                /*
                 * ==========================================
                 * SAVE SELLER REPORT
                 * ==========================================
                 */
                sellerReportService.updateSellerReport(
                        report
                );
            }
        }

        /*
         * ==============================================
         * RESPONSE
         * ==============================================
         */

        ApiResponse response = new ApiResponse();

        if (paymentSuccess) {

            response.setMessage(
                    "Payment success"
            );

            return new ResponseEntity<>(
                    response,
                    HttpStatus.CREATED
            );

        } else {

            response.setMessage(
                    "Payment failed"
            );

            return new ResponseEntity<>(
                    response,
                    HttpStatus.BAD_REQUEST
            );
        }
    }
}