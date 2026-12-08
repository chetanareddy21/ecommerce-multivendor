package com.govind.ecommerce.service.impl;

import com.govind.ecommerce.model.Order;
import com.govind.ecommerce.model.Seller;
import com.govind.ecommerce.model.Transaction;
import com.govind.ecommerce.repository.SellerRepository;
import com.govind.ecommerce.repository.TransactionRepository;
import com.govind.ecommerce.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl
        implements TransactionService {

    private final TransactionRepository transactionRepository;

    private final SellerRepository sellerRepository;


    /* =====================================================
       CREATE TRANSACTION
    ===================================================== */

    @Override
    public Transaction createTransaction(
            Order order
    ) {

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order cannot be null"
            );
        }


        if (order.getSellerId() == null) {

            throw new IllegalArgumentException(
                    "Seller ID is missing in order"
            );
        }


        Seller seller =
                sellerRepository
                        .findById(
                                order.getSellerId()
                        )
                        .orElseThrow(
                                () ->
                                        new IllegalArgumentException(
                                                "Seller not found with id: "
                                                        + order.getSellerId()
                                        )
                        );


        Transaction transaction =
                new Transaction();


        transaction.setSeller(
                seller
        );


        transaction.setCustomer(
                order.getUser()
        );


        transaction.setOrder(
                order
        );


        transaction.setAmount(
                order.getTotalSellingPrice()
        );


        return transactionRepository.save(
                transaction
        );
    }


    /* =====================================================
       SELLER TRANSACTIONS
    ===================================================== */

    @Override
    public List<Transaction> getTransactionBySellerId(
            Seller seller
    ) {

        return transactionRepository
                .findBySellerId(
                        seller.getId()
                );
    }


    /* =====================================================
       ALL TRANSACTIONS
    ===================================================== */

    @Override
    public List<Transaction> getAllTransactions() {

        return transactionRepository.findAll();
    }
}