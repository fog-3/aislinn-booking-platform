package com.aislinnrentals.api.service;

import com.aislinnrentals.api.model.Apartment;
import com.aislinnrentals.api.repository.ApartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

@Service
public class ApartmentService {

    private final ApartmentRepository apartmentRepository;

    @Autowired
    public ApartmentService(ApartmentRepository apartmentRepository) {
        this.apartmentRepository = apartmentRepository;
    }

    public List<Apartment> getAllApartments() {
        return apartmentRepository.findAll();
    }

    public Optional<Apartment> getApartmentById(Long id) {
        return apartmentRepository.findById(id);
    }

    public Apartment createApartment(Apartment apartment) {
        apartment.setCreatedAt(LocalDateTime.now());
        apartment.setUpdatedAt(LocalDateTime.now());
        return apartmentRepository.save(apartment);
    }

    public Apartment updateApartment(Long id, Apartment updates) {
        Optional<Apartment> maybe = apartmentRepository.findById(id);
        if (maybe.isEmpty()) return null;
        Apartment apt = maybe.get();
        
        if (updates.getTitle() != null) apt.setTitle(updates.getTitle());
        if (updates.getDescription() != null) apt.setDescription(updates.getDescription());
        if (updates.getBasePricePerNight() != null) apt.setBasePricePerNight(updates.getBasePricePerNight());
        if (updates.getIsShortTermActive() != null) apt.setIsShortTermActive(updates.getIsShortTermActive());
        if (updates.getIsLongTermActive() != null) apt.setIsLongTermActive(updates.getIsLongTermActive());
        if (updates.getIsForSale() != null) apt.setIsForSale(updates.getIsForSale());
        if (updates.getAmenities() != null && !updates.getAmenities().isEmpty()) apt.setAmenities(updates.getAmenities());
        if (updates.getAddress() != null) apt.setAddress(updates.getAddress());
        if (updates.getLatitude() != null) apt.setLatitude(updates.getLatitude());
        if (updates.getLongitude() != null) apt.setLongitude(updates.getLongitude());
        if (updates.getMinBookingDays() != null) apt.setMinBookingDays(updates.getMinBookingDays());
        
        apt.setUpdatedAt(LocalDateTime.now());
        return apartmentRepository.save(apt);
    }

    public boolean deleteApartment(Long id) {
        if (!apartmentRepository.existsById(id)) return false;
        apartmentRepository.deleteById(id);
        return true;
    }
}
