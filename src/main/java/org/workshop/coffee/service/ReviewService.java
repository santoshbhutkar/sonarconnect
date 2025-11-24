package org.workshop.coffee.service;

import org.workshop.coffee.domain.Product;
import org.workshop.coffee.domain.Person;
import org.workshop.coffee.domain.Review;
import org.workshop.coffee.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private ProductService productService;

    @Autowired
    private PersonService personService;

    public Review save(Review review) {
        return reviewRepository.save(review);
    }

    public void delete(Long reviewId) {
        reviewRepository.deleteById(reviewId);
    }

    public Review getReview(Long reviewId) {
        Optional<Review> review = reviewRepository.findById(reviewId);
        return review.orElse(null);
    }

    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }

    public List<Review> getReviewsByProduct(Long productId) {
        return reviewRepository.findByProductIdOrderByCreatedAtDesc(productId);
    }

    public List<Review> getReviewsByProduct(Product product) {
        return reviewRepository.findByProduct(product);
    }

    public List<Review> getReviewsByReviewer(Long reviewerId) {
        return reviewRepository.findByReviewerId(reviewerId);
    }

    public Double getAverageRatingByProduct(Long productId) {
        List<Review> reviews = reviewRepository.findByProductId(productId);
        if (reviews.isEmpty()) {
            return 0.0;
        }
        double sum = reviews.stream()
                .mapToInt(Review::getRating)
                .sum();
        return sum / reviews.size();
    }

    public Review createReview(Long productId, Long reviewerId, Integer rating, String comment) {
        Product product = productService.getProduct(productId);
        Person reviewer = personService.findById(reviewerId);
        
        if (product == null || reviewer == null) {
            throw new IllegalArgumentException("Product or Reviewer not found");
        }

        Review review = new Review(product, reviewer, rating, comment);
        return reviewRepository.save(review);
    }
}

