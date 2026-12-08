package com.govind.ecommerce.config;

import com.govind.ecommerce.domain.HomeCategorySection;
import com.govind.ecommerce.model.HomeCategory;
import com.govind.ecommerce.repository.HomeCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ShopByCategoryDataInitializer implements CommandLineRunner {

    private final HomeCategoryRepository homeCategoryRepository;

    @Override
    public void run(String... args) {

        List<HomeCategory> existingCategories =
                homeCategoryRepository.findBySection(
                        HomeCategorySection.SHOP_BY_CATEGORIES
                );

        if (!existingCategories.isEmpty()) {
            return;
        }

        List<HomeCategory> categories = List.of(

                new HomeCategory(
                        null,
                        "Laptop",
                        "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=500",
                        "laptop",
                        HomeCategorySection.SHOP_BY_CATEGORIES
                ),

                new HomeCategory(
                        null,
                        "Desktop",
                        "https://images.unsplash.com/photo-1593640408182-31c70c8268f5?w=500",
                        "desktop",
                        HomeCategorySection.SHOP_BY_CATEGORIES
                ),

                new HomeCategory(
                        null,
                        "MacBook",
                        "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=500",
                        "macbook",
                        HomeCategorySection.SHOP_BY_CATEGORIES
                ),

                new HomeCategory(
                        null,
                        "iPad",
                        "https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=500",
                        "ipad",
                        HomeCategorySection.SHOP_BY_CATEGORIES
                ),

                new HomeCategory(
                        null,
                        "iPhone",
                        "https://images.unsplash.com/photo-1592899677977-9c10ca588bbd?w=500",
                        "iphone",
                        HomeCategorySection.SHOP_BY_CATEGORIES
                ),

                new HomeCategory(
                        null,
                        "Watches",
                        "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=500",
                        "watches",
                        HomeCategorySection.SHOP_BY_CATEGORIES
                ),

                new HomeCategory(
                        null,
                        "Mouse",
                        "https://images.unsplash.com/photo-1527814050087-3793815479db?w=500",
                        "mouse",
                        HomeCategorySection.SHOP_BY_CATEGORIES
                ),

                new HomeCategory(
                        null,
                        "Electronic Pen",
                        "https://images.unsplash.com/photo-1585338107529-13afc5f02586?w=500",
                        "electronic_pen",
                        HomeCategorySection.SHOP_BY_CATEGORIES
                )
        );

        homeCategoryRepository.saveAll(categories);

        System.out.println(
                "Shop By Category data inserted successfully."
        );
    }
}