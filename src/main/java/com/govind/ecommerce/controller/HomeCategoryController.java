package com.govind.ecommerce.controller;

import com.govind.ecommerce.model.Home;
import com.govind.ecommerce.model.HomeCategory;
import com.govind.ecommerce.service.HomeCategoryService;
import com.govind.ecommerce.service.HomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class HomeCategoryController {

    private final HomeCategoryService homeCategoryService;
    private final HomeService homeService;

    @PostMapping("/home/categories")
    public ResponseEntity<?> createHomeCategories(
            @RequestBody List<HomeCategory> homeCategories) {

        List<HomeCategory> categories =
                homeCategoryService.createCategories(homeCategories);

        Home home =
                homeService.createHomePageData(categories);

        return new ResponseEntity<>(
                home,
                HttpStatus.ACCEPTED
        );
    }

    @GetMapping("/admin/home-category")
    public ResponseEntity<List<HomeCategory>> getHomeCategory()
            throws Exception {

        return ResponseEntity.ok(
                homeCategoryService.getAllHomeCategories()
        );
    }

    @GetMapping("/admin/shop-by-category")
    public ResponseEntity<List<HomeCategory>> getShopByCategories() {

        return ResponseEntity.ok(
                homeCategoryService.getShopByCategories()
        );
    }

    @PostMapping("/admin/shop-by-category")
    public ResponseEntity<HomeCategory> createShopByCategory(
            @RequestBody HomeCategory homeCategory) {

        HomeCategory category =
                homeCategoryService.createShopByCategory(
                        homeCategory
                );

        return ResponseEntity.ok(category);
    }

    @PatchMapping("/admin/home-category/{id}")
    public ResponseEntity<HomeCategory> updateHomeCategory(
            @PathVariable Long id,
            @RequestBody HomeCategory homeCategory)
            throws Exception {

        HomeCategory updatedCategory =
                homeCategoryService.updateHomeCategory(
                        homeCategory,
                        id
                );

        return ResponseEntity.ok(updatedCategory);
    }
}