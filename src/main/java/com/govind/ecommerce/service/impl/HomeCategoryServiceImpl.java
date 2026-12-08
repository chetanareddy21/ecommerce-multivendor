package com.govind.ecommerce.service.impl;

import com.govind.ecommerce.domain.HomeCategorySection;
import com.govind.ecommerce.model.HomeCategory;
import com.govind.ecommerce.repository.HomeCategoryRepository;
import com.govind.ecommerce.service.HomeCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HomeCategoryServiceImpl implements HomeCategoryService {

    private final HomeCategoryRepository homeCategoryRepository;

    @Override
    public HomeCategory createHomeCategory(HomeCategory homeCategory) {
        return homeCategoryRepository.save(homeCategory);
    }

    @Override
    public List<HomeCategory> createCategories(
            List<HomeCategory> homeCategories) {

        if (homeCategoryRepository.findAll().isEmpty()) {
            return homeCategoryRepository.saveAll(homeCategories);
        }

        return homeCategoryRepository.findAll();
    }

    @Override
    public HomeCategory updateHomeCategory(
            HomeCategory category,
            Long id) throws Exception {

        HomeCategory existingCategory =
                homeCategoryRepository.findById(id)
                        .orElseThrow(() ->
                                new Exception("Category not found"));

        if (category.getImage() != null) {
            existingCategory.setImage(category.getImage());
        }

        if (category.getCategoryId() != null) {
            existingCategory.setCategoryId(category.getCategoryId());
        }

        if (category.getName() != null) {
            existingCategory.setName(category.getName());
        }

        if (category.getSection() != null) {
            existingCategory.setSection(category.getSection());
        }

        return homeCategoryRepository.save(existingCategory);
    }

    @Override
    public List<HomeCategory> getAllHomeCategories() {
        return homeCategoryRepository.findAll();
    }

    @Override
    public List<HomeCategory> getShopByCategories() {

        return homeCategoryRepository.findBySection(
                HomeCategorySection.SHOP_BY_CATEGORIES
        );
    }

    @Override
    public HomeCategory createShopByCategory(
            HomeCategory homeCategory) {

        homeCategory.setSection(
                HomeCategorySection.SHOP_BY_CATEGORIES
        );

        return homeCategoryRepository.save(homeCategory);
    }
}