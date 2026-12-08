package com.govind.ecommerce.controller;

import com.govind.ecommerce.model.Seller;
import com.govind.ecommerce.model.Transaction;
import com.govind.ecommerce.service.SellerService;
import com.govind.ecommerce.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;
    private final SellerService sellerService;

    /*
     * GET:
     * /api/transactions/seller
     *
     * Returns transactions belonging
     * to the currently logged-in seller.
     */

    @GetMapping("/seller")
    public ResponseEntity<List<Transaction>> getTransactionBySeller(
            @RequestHeader("Authorization") String jwt
    ) throws Exception {

        Seller seller =
                sellerService.getSellerProfile(jwt);

        List<Transaction> transactions =
                transactionService.getTransactionBySellerId(seller);

        return ResponseEntity.ok(transactions);
    }

    /*
     * GET:
     * /api/transactions
     *
     * Returns all transactions.
     */

    @GetMapping
    public ResponseEntity<List<Transaction>> getAllTransactions() {

        List<Transaction> transactions =
                transactionService.getAllTransactions();

        return ResponseEntity.ok(transactions);
    }
}