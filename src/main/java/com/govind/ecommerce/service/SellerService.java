package com.govind.ecommerce.service;

import com.govind.ecommerce.domain.AccountStatus;
import com.govind.ecommerce.exceptions.SellerException;
import com.govind.ecommerce.model.Order;
import com.govind.ecommerce.model.Seller;
import com.govind.ecommerce.response.SellerDashboardResponse;
import com.govind.ecommerce.response.SellerTransactionResponse;

import java.util.List;

public interface SellerService {

    Seller getSellerProfile(String jwt) throws Exception;

    Seller createSeller(Seller seller) throws Exception;

    Seller getSellerById(Long id) throws SellerException;

    Seller getSellerByEmail(String email) throws Exception;

    List<Seller> getAllSellers(AccountStatus accountStatus);

    Seller updateSeller(Long id, Seller seller) throws Exception;

    void deleteSeller(Long id) throws Exception;

    Seller verifyEmail(String email, String otp) throws Exception;

    Seller updateSellerAccountStatus(
            Long sellerId,
            AccountStatus status
    ) throws Exception;

    SellerDashboardResponse getSellerDashboard(
            String jwt
    ) throws Exception;

    List<Order> getSellerOrders(
            String jwt
    ) throws Exception;

    List<SellerTransactionResponse> getSellerTransactions(
            String jwt
    ) throws Exception;
}