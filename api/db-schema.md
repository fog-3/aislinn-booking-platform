# Aislinn Rentals - Database Schema & JPA Entity Specification

**Database:** PostgreSQL

**Framework:** Spring Boot (Spring Data JPA)

## Overview
This document defines the relational database schema for a boutique apartment rental platform. The application uses Role-Based Access Control (RBAC) where only Administrators authenticate. 

## 1. Table: `apartments`
Represents the physical properties.
- `id`: BIGSERIAL (Primary Key)
- `title`: VARCHAR(255) NOT NULL
- `description`: TEXT
- `base_price_per_night`: DECIMAL(10, 2) (Used for short-term rentals)
- `is_short_term_active`: BOOLEAN DEFAULT TRUE (Can be booked weekly in summer)
- `is_long_term_active`: BOOLEAN DEFAULT FALSE (Requires manual contact)
- `is_for_sale`: BOOLEAN DEFAULT FALSE
- `amenities`: TEXT[] (PostgreSQL Array of Strings representing ENUM values e.g., 'WIFI', 'POOL', 'AC')
- `created_at`: TIMESTAMP
- `updated_at`: TIMESTAMP
- `address`: VARCHAR(512) NOT NULL (Human-readable street address)
- `latitude`: DECIMAL(10, 8) (For map rendering on frontend)
- `longitude`: DECIMAL(11, 8) (For map rendering on frontend)
- `min_booking_days`: INTEGER DEFAULT 1 (Baseline minimum stay required)

## 2. Table: `apartment_images`
Handles multiple images per apartment and their display order.
- `id`: BIGSERIAL (Primary Key)
- `apartment_id`: BIGINT (Foreign Key -> apartments.id, ON DELETE CASCADE)
- `image_url`: VARCHAR(512) NOT NULL
- `display_order`: INTEGER NOT NULL (Determines the sequence in the UI carousel)
- **Relationship:** Many-to-One with `apartments`.

## 3. Table: `availabilities`
Defines specific ranges of dates for a given apartment and their current state. This allows the admin to explicitly open, block, or book calendar weeks.
- `id`: BIGSERIAL (Primary Key)
- `apartment_id`: BIGINT (Foreign Key -> apartments.id, ON DELETE CASCADE)
- `start_date`: DATE NOT NULL
- `end_date`: DATE NOT NULL
- `price_per_night`: DECIMAL(10, 2) (Overrides the apartment's base price for this specific period)
- `min_booking_days_override`: INTEGER (Optional. If set, overrides the apartment's baseline minimum stay for this specific date range)
- `status`: ENUM ('AVAILABLE', 'BLOCKED') NOT NULL DEFAULT BLOCKED
- **Relationship:** Many-to-One with `apartments`.

## 4. Table: `bookings`
Stores user requests for short-term rentals.
- `id`: BIGSERIAL (Primary Key)
- `apartment_id`: BIGINT (Foreign Key -> apartments.id, ON DELETE RESTRICT)
- `guest_name`: VARCHAR(255) NOT NULL
- `email`: VARCHAR(255) NOT NULL
- `phone`: VARCHAR(50) NOT NULL
- `start_date`: DATE NOT NULL
- `end_date`: DATE NOT NULL
- `total_price`: DECIMAL(10, 2)
- `status`: ENUM ('PENDING', 'ACCEPTED', 'REJECTED') DEFAULT 'PENDING'
- `created_at`: TIMESTAMP
- **Relationship:** Many-to-One with `apartments`.

## 5. Table: `admin_users`
Stores administrator credentials. No public user registration exists.
- `id`: BIGSERIAL (Primary Key)
- `email`: VARCHAR(255) UNIQUE NOT NULL
- `password_hash`: VARCHAR(255) NOT NULL (Argon2 or BCrypt)

## 6. Table: `reviews`
Stores guest reviews/comments. Supports direct submission (requires admin approval) or manual import from third-party platforms by the admin.
- `id`: BIGSERIAL (Primary Key)
- `apartment_id`: BIGINT (Foreign Key -> apartments.id, ON DELETE CASCADE)
- `author_name`: VARCHAR(255) NOT NULL (e.g., "John Doe")
- `platform_source`: VARCHAR(50) DEFAULT 'DIRECT' (e.g., 'DIRECT', 'AIRBNB', 'BOOKING')
- `rating`: DOUBLE NOT NULL (e.g., 1 to 5 stars, could be 4,5 stars but that's all, no more decimals, isn't necesary to add this restriction in the database)
- `comment_text`: TEXT NOT NULL
- `status`: ENUM ('PENDING', 'APPROVED', 'REJECTED') DEFAULT 'PENDING'
- `created_at`: TIMESTAMP
- **Relationship:** Many-to-One with `apartments`.

## 7. Table: `password_reset_tokens`
Stores short-lived OTP codes for admin password recovery.
- `id`: BIGSERIAL (Primary Key)
- `admin_user_id`: BIGINT (Foreign Key -> admin_users.id, ON DELETE CASCADE)
- `otp_code`: VARCHAR(10) NOT NULL
- `expires_at`: TIMESTAMP NOT NULL (Set to 8 minutes from creation)

## Copilot Implementation Instructions:
1. Generate Spring Boot `@Entity` classes for all tables.
2. Use `java.time.LocalDate` for `DATE` columns and `java.time.LocalDateTime` for `TIMESTAMP` columns.
3. Configure `CascadeType.ALL` and `orphanRemoval = true` on the `Apartment` entity for the `images` and `availabilities` lists.
4. Map the `amenities` column using `@ElementCollection` and `@Enumerated(EnumType.STRING)`.
5. Generate Spring Data JPA Repository interfaces for all entities.
6. For `AdminUser`, do not map a role column. Spring Security should grant `ROLE_ADMIN` in memory upon successful authentication.
