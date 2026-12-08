package com.govind.ecommerce.controller;

import com.govind.ecommerce.model.Deal;
import com.govind.ecommerce.response.ApiResponse;
import com.govind.ecommerce.service.DealService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/deals")
public class DealController {

    private final DealService dealService;

    // GET ALL DEALS
    @GetMapping
    public ResponseEntity<List<Deal>> getDeals() {
        List<Deal> deals = dealService.getDeals();
        return ResponseEntity.ok(deals);
    }

    // CREATE DEAL
    @PostMapping
    public ResponseEntity<Deal> createDeal(
            @RequestBody Deal deal) throws Exception {

        Deal createdDeal = dealService.createDeal(deal);

        return new ResponseEntity<>(
                createdDeal,
                HttpStatus.ACCEPTED
        );
    }

    // UPDATE DEAL
    @PatchMapping("/{id}")
    public ResponseEntity<Deal> updateDeal(
            @PathVariable Long id,
            @RequestBody Deal deal) throws Exception {

        Deal updatedDeal = dealService.updateDeal(deal, id);

        return ResponseEntity.ok(updatedDeal);
    }

    // DELETE DEAL
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteDeal(
            @PathVariable Long id) throws Exception {

        dealService.deleteDeal(id);

        ApiResponse apiResponse = new ApiResponse();
        apiResponse.setMessage("Deal deleted successfully");

        return new ResponseEntity<>(
                apiResponse,
                HttpStatus.ACCEPTED
        );
    }
}