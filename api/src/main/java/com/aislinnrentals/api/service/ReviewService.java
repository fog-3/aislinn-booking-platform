package com.aislinnrentals.api.service;

import com.aislinnrentals.api.model.Review;
import com.aislinnrentals.api.model.ReviewStatus;
import com.aislinnrentals.api.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;

    @Autowired
    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    public Review createReview(Review review) {
        review.setCreatedAt(LocalDateTime.now());
        review.setStatus(ReviewStatus.PENDING);
        return reviewRepository.save(review);
    }

    public Page<Review> getApprovedReviewsByApartment(Long apartmentId, Pageable pageable) {
        return reviewRepository.findByApartmentIdAndStatus(apartmentId, ReviewStatus.APPROVED, pageable);
    }

    public List<Review> getPendingReviews() {
        return reviewRepository.findAll().stream()
                .filter(r -> r.getStatus() == ReviewStatus.PENDING)
                .toList();
    }

    public Optional<Review> getReviewById(Long id) {
        return reviewRepository.findById(id);
    }

    public Review approveReview(Long id) {
        Optional<Review> maybe = reviewRepository.findById(id);
        if (maybe.isEmpty()) return null;
        Review review = maybe.get();
        review.setStatus(ReviewStatus.APPROVED);
        return reviewRepository.save(review);
    }

    public Review rejectReview(Long id) {
        Optional<Review> maybe = reviewRepository.findById(id);
        if (maybe.isEmpty()) return null;
        Review review = maybe.get();
        review.setStatus(ReviewStatus.REJECTED);
        return reviewRepository.save(review);
    }

    public boolean deleteReview(Long id) {
        if (!reviewRepository.existsById(id)) return false;
        reviewRepository.deleteById(id);
        return true;
    }
}
