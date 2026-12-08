package com.govind.ecommerce.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SellerDashboardResponse {

    private Long totalProducts;
    private Long totalOrders;
    private Double totalRevenue;
    private Long totalTransactions;

    private Long pendingOrders;
    private Long confirmedOrders;
    private Long shippedOrders;
    private Long deliveredOrders;
    private Long cancelledOrders;

    private List<RecentOrder> recentOrders;
    private List<TopProduct> topProducts;


    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecentOrder {

        private Long id;
        private String customer;
        private String product;
        private Integer amount;
        private String status;
    }


    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopProduct {

        private Long id;
        private String name;
        private Long sold;
        private Integer revenue;
    }
}