package com.aislinnrentals.api.repository;

import com.aislinnrentals.api.model.ApartmentImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ApartmentImageRepository extends JpaRepository<ApartmentImage, Long> {
}
