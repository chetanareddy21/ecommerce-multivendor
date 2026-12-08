package com.govind.ecommerce.service.impl;


import com.govind.ecommerce.model.Product;
import com.govind.ecommerce.model.Review;
import com.govind.ecommerce.model.User;
import com.govind.ecommerce.request.CreateReviewRequest;
import com.govind.ecommerce.repository.ReviewRepository;
import com.govind.ecommerce.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {
    private final ReviewRepository reviewRepository;

    @Override
    public Review createReview(CreateReviewRequest req, User user, Product product) {
        Review review = new Review();
        review.setUser(user);
        review.setProduct(product);
        review.setReviewText(req.getReviewText());
        review.setRating(req.getReviewRating());
        review.setProductImages(req.getProductImages());
        product.getReviews().add(review);
        return reviewRepository.save(review);
    }

    @Override
    public List<Review> findReviewByProductId(Long productId) {

        return reviewRepository.findByProductId(productId);
    }

    @Override
    public Review updateReview(Long reviewId, String reviewText, double rating, Long userId) throws Exception {
        Review review = findReviewById(reviewId);
        if(review.getUser().getId().equals(userId)){
            review.setReviewText(reviewText);
            review.setRating(rating);
            return reviewRepository.save(review);
        }
        throw new Exception("you cant update this review");

    }

    @Override
    public void deleteReview(Long reviewId, Long userId) throws Exception {
        Review review = findReviewById(reviewId);
        if (review.getUser().getId().equals(userId)) {
            throw new Exception("you cant delete this review");
        }
        reviewRepository.delete(review);


    }

    @Override
    public Review findReviewById(Long reviewId) throws Exception {
        return reviewRepository.findById(reviewId).orElseThrow(() ->
                new Exception("review not found"));
    }
}
