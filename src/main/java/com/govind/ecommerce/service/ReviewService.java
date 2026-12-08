package com.govind.ecommerce.service;

import com.govind.ecommerce.model.Product;
import com.govind.ecommerce.model.Review;
import com.govind.ecommerce.model.User;
import com.govind.ecommerce.request.CreateReviewRequest;

import java.util.List;

public interface ReviewService {

    Review createReview(CreateReviewRequest req, User user, Product product);

    List<Review> findReviewByProductId(Long productId);

    Review findReviewById(Long reviewId) throws Exception;

    Review updateReview(Long reviewId,
                        String reviewText,
                        double rating,
                        Long userId) throws Exception;

    void deleteReview(Long reviewId,
                      Long userId) throws Exception;

}