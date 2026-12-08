package com.govind.ecommerce.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SellerTransactionResponse {

    private Long id;

    private LocalDateTime date;

    private String customerName;

    private String customerEmail;

    private Long orderId;

    private String orderNumber;

    private Integer amount;
}