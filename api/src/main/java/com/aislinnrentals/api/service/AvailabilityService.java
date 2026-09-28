package com.aislinnrentals.api.service;

import com.aislinnrentals.api.model.Availability;
import com.aislinnrentals.api.repository.AvailabilityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;
import java.util.List;

@Service
public class AvailabilityService {

    private final AvailabilityRepository availabilityRepository;

    @Autowired
    public AvailabilityService(AvailabilityRepository availabilityRepository) {
        this.availabilityRepository = availabilityRepository;
    }

    public Availability createAvailability(Availability availability) {
        return availabilityRepository.save(availability);
    }

    public List<Availability> getAvailabilitiesByApartmentId(Long apartmentId) {
        return availabilityRepository.findAll().stream()
                .filter(a -> a.getApartment().getId().equals(apartmentId))
                .toList();
    }

    public Optional<Availability> getAvailabilityById(Long id) {
        return availabilityRepository.findById(id);
    }

    public Availability updateAvailability(Long id, Availability updates) {
        Optional<Availability> maybe = availabilityRepository.findById(id);
        if (maybe.isEmpty()) return null;
        Availability avail = maybe.get();
        
        if (updates.getStartDate() != null) avail.setStartDate(updates.getStartDate());
        if (updates.getEndDate() != null) avail.setEndDate(updates.getEndDate());
        if (updates.getPricePerNight() != null) avail.setPricePerNight(updates.getPricePerNight());
        if (updates.getMinBookingDaysOverride() != null) avail.setMinBookingDaysOverride(updates.getMinBookingDaysOverride());
        if (updates.getStatus() != null) avail.setStatus(updates.getStatus());
        
        return availabilityRepository.save(avail);
    }

    public boolean deleteAvailability(Long id) {
        if (!availabilityRepository.existsById(id)) return false;
        availabilityRepository.deleteById(id);
        return true;
    }
}
