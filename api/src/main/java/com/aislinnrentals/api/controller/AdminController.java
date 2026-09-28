package com.aislinnrentals.api.controller;

import com.aislinnrentals.api.model.Apartment;
import com.aislinnrentals.api.model.Availability;
import com.aislinnrentals.api.model.Booking;
import com.aislinnrentals.api.model.enumerated.BookingStatus;
import com.aislinnrentals.api.model.Review;
import com.aislinnrentals.api.service.ApartmentService;
import com.aislinnrentals.api.service.AvailabilityService;
import com.aislinnrentals.api.service.BookingService;
import com.aislinnrentals.api.service.ReviewService;
import com.aislinnrentals.api.exception.ResourceNotFoundException;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin API", description = "Protected admin endpoints")
public class AdminController {

    private final ApartmentService apartmentService;
    private final AvailabilityService availabilityService;
    private final BookingService bookingService;
    private final ReviewService reviewService;

    @Autowired
    public AdminController(ApartmentService apartmentService, AvailabilityService availabilityService, 
                           BookingService bookingService, ReviewService reviewService) {
        this.apartmentService = apartmentService;
        this.availabilityService = availabilityService;
        this.bookingService = bookingService;
        this.reviewService = reviewService;
    }

    @PostMapping("/apartments")
    public ResponseEntity<Apartment> createApartment(@RequestBody Apartment apartment) {
        Apartment created = apartmentService.createApartment(apartment);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/apartments/{id}")
    public ResponseEntity<Apartment> updateApartment(@PathVariable Long id, @RequestBody Apartment updates) {
        Apartment updated = apartmentService.updateApartment(id, updates);
        if (updated == null) throw new ResourceNotFoundException("Apartment not found");
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/apartments/{id}")
    public ResponseEntity<?> deleteApartment(@PathVariable Long id) {
        boolean deleted = apartmentService.deleteApartment(id);
        if (!deleted) throw new ResourceNotFoundException("Apartment not found");
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/availabilities")
    public ResponseEntity<Availability> createAvailability(@RequestBody Availability availability) {
        Availability created = availabilityService.createAvailability(availability);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/bookings")
    public ResponseEntity<List<Booking>> getBookings(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            @RequestParam(required = false) Long apartmentId) {
        List<Booking> bookings = bookingService.getBookingsByDateRange(startDate, endDate, apartmentId);
        return ResponseEntity.ok(bookings);
    }

    @PostMapping("/bookings")
    public ResponseEntity<Booking> createBooking(@RequestBody Booking booking) {
        Booking created = bookingService.createBooking(booking);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PatchMapping("/bookings/{id}/status")
    public ResponseEntity<Booking> updateBookingStatus(@PathVariable Long id, @RequestBody StatusUpdateRequest req) {
        Booking updated = bookingService.updateBookingStatus(id, BookingStatus.valueOf(req.getStatus().toUpperCase()));
        if (updated == null) throw new ResourceNotFoundException("Booking not found");
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/reviews/pending")
    public ResponseEntity<List<Review>> getPendingReviews() {
        List<Review> pending = reviewService.getPendingReviews();
        return ResponseEntity.ok(pending);
    }

    @PatchMapping("/reviews/{id}/approve")
    public ResponseEntity<Review> approveReview(@PathVariable Long id) {
        Review approved = reviewService.approveReview(id);
        if (approved == null) throw new ResourceNotFoundException("Review not found");
        return ResponseEntity.ok(approved);
    }

    public static class StatusUpdateRequest {
        private String status;
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }
}
