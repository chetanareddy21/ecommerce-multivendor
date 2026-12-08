package com.govind.ecommerce.controller;

import com.govind.ecommerce.model.ElectronicsCategory;
import com.govind.ecommerce.service.ElectronicsCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ElectronicsCategoryController {

    private final ElectronicsCategoryService electronicsCategoryService;

    // Get all electronics categories
    @GetMapping("/admin/electronics-category")
    public ResponseEntity<List<ElectronicsCategory>>
    getAllElectronicsCategories() {

        List<ElectronicsCategory> categories =
                electronicsCategoryService
                        .getAllElectronicsCategories();

        return ResponseEntity.ok(categories);
    }

    // Create electronics category
    @PostMapping("/admin/electronics-category")
    public ResponseEntity<ElectronicsCategory>
    createElectronicsCategory(
            @RequestBody ElectronicsCategory category
    ) {

        ElectronicsCategory createdCategory =
                electronicsCategoryService
                        .createElectronicsCategory(category);

        return new ResponseEntity<>(
                createdCategory,
                HttpStatus.CREATED
        );
    }

    // Update electronics category
    @PatchMapping("/admin/electronics-category/{id}")
    public ResponseEntity<ElectronicsCategory>
    updateElectronicsCategory(
            @PathVariable Long id,
            @RequestBody ElectronicsCategory category
    ) throws Exception {

        ElectronicsCategory updatedCategory =
                electronicsCategoryService
                        .updateElectronicsCategory(category, id);

        return ResponseEntity.ok(updatedCategory);
    }
}