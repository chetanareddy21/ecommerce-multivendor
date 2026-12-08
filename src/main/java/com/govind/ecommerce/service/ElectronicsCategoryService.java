package com.govind.ecommerce.service;

import com.govind.ecommerce.model.ElectronicsCategory;

import java.util.List;

public interface ElectronicsCategoryService {

    ElectronicsCategory createElectronicsCategory(
            ElectronicsCategory category
    );

    List<ElectronicsCategory> getAllElectronicsCategories();

    ElectronicsCategory updateElectronicsCategory(
            ElectronicsCategory category,
            Long id
    ) throws Exception;
}