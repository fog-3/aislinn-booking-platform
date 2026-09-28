package com.aislinnrentals.api.service;

import com.aislinnrentals.api.model.Booking;
import com.aislinnrentals.api.model.Availability;
import com.aislinnrentals.api.model.enumerated.AvailabilityStatus;
import com.aislinnrentals.api.model.enumerated.BookingStatus;
import com.aislinnrentals.api.repository.BookingRepository;
import com.aislinnrentals.api.repository.AvailabilityRepository;
import com.aislinnrentals.api.repository.ApartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final AvailabilityRepository availabilityRepository;
    private final ApartmentRepository apartmentRepository;

    @Autowired
    public BookingService(BookingRepository bookingRepository, AvailabilityRepository availabilityRepository, ApartmentRepository apartmentRepository) {
        this.bookingRepository = bookingRepository;
        this.availabilityRepository = availabilityRepository;
        this.apartmentRepository = apartmentRepository;
    }

    public Booking createBooking(Booking booking) {
        booking.setCreatedAt(LocalDateTime.now());
        booking.setStatus(BookingStatus.PENDING);
        Booking saved = bookingRepository.save(booking);
        return saved;
    }

    public List<Booking> getBookingsByDateRange(LocalDate startDate, LocalDate endDate, Long apartmentId) {
        List<Booking> all = bookingRepository.findAll();
        return all.stream()
                .filter(b -> !(b.getEndDate().isBefore(startDate) || b.getStartDate().isAfter(endDate)))
                .filter(b -> apartmentId == null || b.getApartment().getId().equals(apartmentId))
                .toList();
    }

    public Optional<Booking> getBookingById(Long id) {
        return bookingRepository.findById(id);
    }

    public Booking updateBookingStatus(Long id, BookingStatus newStatus) {
        Optional<Booking> maybe = bookingRepository.findById(id);
        if (maybe.isEmpty()) return null;
        Booking booking = maybe.get();
        booking.setStatus(newStatus);

        if (newStatus == BookingStatus.ACCEPTED) {
            createAvailabilityBlock(booking);
        }

        return bookingRepository.save(booking);
    }

    private void createAvailabilityBlock(Booking booking) {
        Availability avail = Availability.builder()
                .apartment(booking.getApartment())
                .startDate(booking.getStartDate())
                .endDate(booking.getEndDate())
                .status(AvailabilityStatus.BLOCKED)
                .build();
        availabilityRepository.save(avail);
    }

    public boolean deleteBooking(Long id) {
        if (!bookingRepository.existsById(id)) return false;
        bookingRepository.deleteById(id);
        return true;
    }
}
