package com.govind.ecommerce.service;

import com.govind.ecommerce.model.Seller;
import com.govind.ecommerce.model.SellerReport;

public interface SellerReportService {
    SellerReport getSellerReport(Seller seller);
    SellerReport updateSellerReport(SellerReport sellerReport);
}
