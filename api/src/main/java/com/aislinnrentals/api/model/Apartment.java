package com.aislinnrentals.api.model;

import com.aislinnrentals.api.model.enumerated.Amenity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "apartments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"images","availabilities"})
public class Apartment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "base_price_per_night")
    private BigDecimal basePricePerNight;

    @Column(name = "is_short_term_active")
    private Boolean isShortTermActive = true;

    @Column(name = "is_long_term_active")
    private Boolean isLongTermActive = false;

    @Column(name = "is_for_sale")
    private Boolean isForSale = false;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "apartment_amenities", joinColumns = @JoinColumn(name = "apartment_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "amenity")
    private List<Amenity> amenities = new ArrayList<>();

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(nullable = false)
    private String address;

    @Column(precision = 10, scale = 8)
    private Double latitude;

    @Column(precision = 11, scale = 8)
    private Double longitude;

    @Column(name = "min_booking_days")
    private Integer minBookingDays = 1;

    @OneToMany(mappedBy = "apartment", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("displayOrder asc")
    private List<ApartmentImage> images = new ArrayList<>();

    @OneToMany(mappedBy = "apartment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Availability> availabilities = new ArrayList<>();
}
