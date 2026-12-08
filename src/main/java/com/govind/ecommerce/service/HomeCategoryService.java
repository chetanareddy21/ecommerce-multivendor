package com.govind.ecommerce.service;

import com.govind.ecommerce.model.HomeCategory;

import java.util.List;

public interface HomeCategoryService {

    HomeCategory createHomeCategory(HomeCategory homeCategory);

    List<HomeCategory> createCategories(
            List<HomeCategory> homeCategories
    );

    HomeCategory updateHomeCategory(
            HomeCategory homeCategory,
            Long id
    ) throws Exception;

    List<HomeCategory> getAllHomeCategories();

    List<HomeCategory> getShopByCategories();

    HomeCategory createShopByCategory(
            HomeCategory homeCategory
    );
}