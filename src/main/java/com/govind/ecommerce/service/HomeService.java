package com.govind.ecommerce.service;

import com.govind.ecommerce.model.Home;
import com.govind.ecommerce.model.HomeCategory;

import java.util.List;

public interface HomeService {
    public Home createHomePageData(List<HomeCategory> allCategories);
}
