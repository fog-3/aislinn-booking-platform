package com.aislinnrentals.api.controller;

import com.aislinnrentals.api.model.Apartment;
import com.aislinnrentals.api.model.Availability;
import com.aislinnrentals.api.model.Booking;
import com.aislinnrentals.api.model.Review;
import com.aislinnrentals.api.service.ApartmentService;
import com.aislinnrentals.api.service.AvailabilityService;
import com.aislinnrentals.api.service.BookingService;
import com.aislinnrentals.api.service.ReviewService;
import com.aislinnrentals.api.exception.ResourceNotFoundException;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/public")
@Tag(name = "Public API", description = "Guest-facing endpoints")
public class PublicController {

    private final ApartmentService apartmentService;
    private final AvailabilityService availabilityService;
    private final BookingService bookingService;
    private final ReviewService reviewService;

    @Autowired
    public PublicController(ApartmentService apartmentService, AvailabilityService availabilityService, 
                            BookingService bookingService, ReviewService reviewService) {
        this.apartmentService = apartmentService;
        this.availabilityService = availabilityService;
        this.bookingService = bookingService;
        this.reviewService = reviewService;
    }

    @GetMapping("/apartments")
    public ResponseEntity<List<Apartment>> getAllApartments() {
        List<Apartment> apartments = apartmentService.getAllApartments();
        return ResponseEntity.ok(apartments);
    }

    @GetMapping("/apartments/{id}/availability")
    public ResponseEntity<List<Availability>> getApartmentAvailability(@PathVariable Long id) {
        apartmentService.getApartmentById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Apartment not found"));
        List<Availability> availabilities = availabilityService.getAvailabilitiesByApartmentId(id);
        return ResponseEntity.ok(availabilities);
    }

    @GetMapping("/apartments/{id}/reviews")
    public ResponseEntity<Page<Review>> getApartmentReviews(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort) {
        apartmentService.getApartmentById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Apartment not found"));
        
        String[] sortParts = sort.split(",");
        Sort.Direction direction = Sort.Direction.fromString(sortParts.length > 1 ? sortParts[1].toUpperCase() : "DESC");
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortParts[0]));
        Page<Review> reviews = reviewService.getApprovedReviewsByApartment(id, pageable);
        return ResponseEntity.ok(reviews);
    }

    @PostMapping("/bookings")
    public ResponseEntity<Booking> createBooking(@RequestBody Booking booking) {
        Booking created = bookingService.createBooking(booking);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/apartments/{id}/reviews")
    public ResponseEntity<?> submitReview(@PathVariable Long id, @RequestBody Review review) {
        apartmentService.getApartmentById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Apartment not found"));
        Apartment apt = apartmentService.getApartmentById(id).get();
        review.setApartment(apt);
        reviewService.createReview(review);
        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }
}
