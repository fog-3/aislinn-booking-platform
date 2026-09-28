package com.aislinnrentals.api.repository;

import com.aislinnrentals.api.model.Review;
import com.aislinnrentals.api.model.enumerated.ReviewStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    Page<Review> findByApartmentIdAndStatus(Long apartmentId, ReviewStatus status, Pageable pageable);
}
