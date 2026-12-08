package com.govind.ecommerce.service.impl;

import com.govind.ecommerce.model.ElectronicsCategory;
import com.govind.ecommerce.repository.ElectronicsCategoryRepository;
import com.govind.ecommerce.service.ElectronicsCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ElectronicsCategoryServiceImpl
        implements ElectronicsCategoryService {

    private final ElectronicsCategoryRepository
            electronicsCategoryRepository;

    @Override
    public ElectronicsCategory createElectronicsCategory(
            ElectronicsCategory category
    ) {
        return electronicsCategoryRepository.save(category);
    }

    @Override
    public List<ElectronicsCategory> getAllElectronicsCategories() {
        return electronicsCategoryRepository.findAll();
    }

    @Override
    public ElectronicsCategory updateElectronicsCategory(
            ElectronicsCategory category,
            Long id
    ) throws Exception {

        ElectronicsCategory existingCategory =
                electronicsCategoryRepository.findById(id)
                        .orElseThrow(
                                () -> new Exception(
                                        "Electronics category not found"
                                )
                        );

        if (category.getName() != null) {
            existingCategory.setName(category.getName());
        }

        if (category.getImage() != null) {
            existingCategory.setImage(category.getImage());
        }

        if (category.getCategoryId() != null) {
            existingCategory.setCategoryId(category.getCategoryId());
        }

        return electronicsCategoryRepository.save(existingCategory);
    }
}