package com.govind.ecommerce.repository;

import com.govind.ecommerce.model.ElectronicsCategory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ElectronicsCategoryRepository
        extends JpaRepository<ElectronicsCategory, Long> {
}