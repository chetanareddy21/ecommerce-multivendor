package com.govind.ecommerce.service.impl;

import com.govind.ecommerce.model.Deal;
import com.govind.ecommerce.model.HomeCategory;
import com.govind.ecommerce.repository.DealRepository;
import com.govind.ecommerce.repository.HomeCategoryRepository;
import com.govind.ecommerce.service.DealService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DealServiceImpl implements DealService {

    private final DealRepository dealRepository;
    private final HomeCategoryRepository homeCategoryRepository;

    @Override
    public List<Deal> getDeals() {
        return dealRepository.findAll();
    }

    @Override
    public Deal createDeal(Deal deal) {

        if (deal.getCategory() == null ||
                deal.getCategory().getId() == null) {
            throw new IllegalArgumentException(
                    "Category is required"
            );
        }

        HomeCategory category =
                homeCategoryRepository.findById(
                        deal.getCategory().getId()
                ).orElseThrow(
                        () -> new IllegalArgumentException(
                                "Home category not found"
                        )
                );

        deal.setCategory(category);

        return dealRepository.save(deal);
    }

    @Override
    public Deal updateDeal(
            Deal deal,
            Long id
    ) throws Exception {

        Deal existingDeal =
                dealRepository.findById(id)
                        .orElseThrow(
                                () -> new Exception(
                                        "Deal not found"
                                )
                        );

        if (deal.getDiscount() != null) {
            existingDeal.setDiscount(
                    deal.getDiscount()
            );
        }

        if (deal.getCategory() != null &&
                deal.getCategory().getId() != null) {

            HomeCategory category =
                    homeCategoryRepository.findById(
                            deal.getCategory().getId()
                    ).orElseThrow(
                            () -> new Exception(
                                    "Home category not found"
                            )
                    );

            existingDeal.setCategory(category);
        }

        return dealRepository.save(existingDeal);
    }

    @Override
    public void deleteDeal(Long id) throws Exception {

        Deal deal =
                dealRepository.findById(id)
                        .orElseThrow(
                                () -> new Exception(
                                        "Deal not found"
                                )
                        );

        dealRepository.delete(deal);
    }
}