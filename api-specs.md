# Aislinn Rentals - REST API Specification

**Framework:** Spring Boot (Spring Web + Spring Security)
**Base URL:** `/api/v1`

## Authentication Policy
- **Public Endpoints (`/api/v1/public/*`):** Accessible by anyone without authentication.
- **Admin Endpoints (`/api/v1/admin/*`):** Requires a valid JWT token passed in the `Authorization: Bearer <token>` header. Returns `403 Forbidden` if missing or invalid.

## Backend Folder Structure (Spring Boot)
Copilot should organize the Java source code into the following package structure to maintain separation of concerns:
```text
src/
├── main/
│   ├── java/
│   │   └── com/aislinnrentals/api/
│   │       ├── AislinnRentalsApplication.java     # Main entry point
│   │       │
│   │       ├── config/                            
│   │       │   ├── OpenApiConfig.java             # Swagger/OpenAPI docs
│   │       │   └── DatabaseSeeder.java            # Initializes first admin user
│   │       │
│   │       ├── security/                          
│   │       │   ├── SecurityConfig.java            # Security rules & CORS
│   │       │   ├── JwtAuthenticationFilter.java   # JWT interceptor
│   │       │   ├── JwtTokenProvider.java          # Token generation/validation
│   │       │   └── CustomUserDetailsService.java  # Loads admin from DB
│   │       │
│   │       ├── controller/                        
│   │       │   ├── AuthController.java            # Login & OTP Password Reset
│   │       │   ├── PublicController.java          # Public API routes
│   │       │   └── AdminController.java           # Protected API routes
│   │       │
│   │       ├── service/                           
│   │       │   ├── AuthService.java               # Auth & OTP logic
│   │       │   ├── ApartmentService.java
│   │       │   └── BookingService.java            # Handles transaction splitting
│   │       │
│   │       ├── repository/                        
│   │       │   ├── ApartmentRepository.java       
│   │       │   └── PasswordResetTokenRepository.java
│   │       │
│   │       ├── model/                             
│   │       │   ├── AdminUser.java
│   │       │   ├── PasswordResetToken.java
│   │       │   └── ...
│   │       │
│   │       ├── dto/                               
│   │       │   ├── request/                       
│   │       │   │   ├── LoginRequest.java
│   │       │   │   └── OtpVerificationRequest.java
│   │       │   └── response/                      
│   │       │       ├── TokenResponse.java
│   │       │       └── ApiError.java
│   │       │
│   │       └── exception/                         
│   │           ├── ResourceNotFoundException.java
│   │           ├── UnauthorizedException.java
│   │           └── GlobalExceptionHandler.java    # @ControllerAdvice
│   │
│   └── resources/
│       └── application.properties
```

## 4. Application Initialization (The "Chicken & Egg" Problem)
To solve the issue of the initial administrator login, the system must include a Database Seeder.
- Create a configuration class implementing `CommandLineRunner`.
- On application startup, check if any users exist in the `admin_users` table.
- If the table is empty, read a default email and plain-text password from `application.properties` (or environment variables).
- Hash the password using `BCryptPasswordEncoder` and save the first admin user to the database.

---

## 1. Public Endpoints (Guest Facing)

### GET `/api/v1/public/apartments`
Fetches all apartments with their primary details and sorted image carousels.
- **Response (200 OK):**
```json
[
  {
    "id": 1,
    "title": "Luxury Beachside Apartment",
    "description": "Beautiful apartment next to the coast...",
    "address": "Calle del Mar 14, Roquetas de Mar",
    "latitude": 36.7624,
    "longitude": -2.6132,
    "basePricePerNight": 85.00,
    "longTermPricePerMonth": 650.00,
    "isShortTermActive": true,
    "isLongTermActive": true,
    "isForSale": false,
    "min_booking_days": 4,
    "amenities": ["WIFI", "POOL", "AC", "PARKING"],
    "images": [
      { "id": 10, "imageUrl": "https://...", "displayOrder": 1 },
      { "id": 11, "imageUrl": "https://...", "displayOrder": 2 }
    ]
  }
]
```

### GET `/api/v1/public/apartments/{id}/availability`

Fetches all custom availability calendar ranges and pricing for a specific apartment.

* **Response (200 OK):**

```json
[
  {
    "id": 45,
    "startDate": "2026-07-01",
    "endDate": "2026-07-08",
    "pricePerNight": 110.00,
    "status": "AVAILABLE"
  },
  {
    "id": 46,
    "startDate": "2026-07-08",
    "endDate": "2026-07-15",
    "pricePerNight": 120.00,
    "status": "BLOCKED"
  }
]
```

### GET `/api/v1/public/apartments/{id}/reviews`
Fetches approved reviews for a specific apartment using standard pagination to optimize frontend loading.
- **Query Parameters:**
  - `page` (Optional, default `0`): The page number to fetch.
  - `size` (Optional, default `10`): The number of reviews per page.
  - `sort` (Optional, default `createdAt,desc`): Sorts the newest reviews first.
- **Response (200 OK):** (Returns a Spring Data Page format)
```json
{
  "content": [
    {
      "id": 5,
      "authorName": "Maria G.",
      "platformSource": "AIRBNB",
      "rating": 5,
      "commentText": "Amazing stay! Close to everything."
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10
  },
  "totalElements": 45,
  "totalPages": 5,
  "last": false
}
```

### POST `/api/v1/public/bookings`

Submits a short-term summer booking request. Backend must validate that dates do not overlap an already booked/blocked range.

* **Request Body:**

```json
{
  "apartmentId": 1,
  "guestName": "John Doe",
  "email": "john@example.com",
  "phone": "+34600123456",
  "startDate": "2026-07-01",
  "endDate": "2026-07-08",
  "totalPrice": 770.00
}
```

* **Response:** `201 Created` with Booking Details (Status defaults to `PENDING`).

### POST `/api/v1/public/apartments/{id}/reviews`

Allows a guest to submit a direct review. Status defaults to `PENDING` (hidden until approved).

* **Request Body:**

```json
{
  "authorName": "Lucas M.",
  "rating": 4,
  "commentText": "Great location, highly recommended!"
}

```

* **Response:** `202 Accepted`.

---

## 2. Authentication & Recovery (Publicly Accessible)

### POST `/api/v1/public/auth/login`
Authenticates the administrator. (Moved from Admin to Public, as the user does not have a token yet).
- **Request Body:** 
```json
{ 
  "email": "admin@example.com", 
  "password": "password123" 
}
```

* **Response (200 OK):** 
```json
{
"token": "eyJhbGciOi..."
}
```

### POST `/api/v1/public/auth/forgot-password`
Initiates the password recovery process. Generates a 6-digit OTP, saves it to `password_reset_tokens` with an 8-minute expiration, and triggers an email to the admin.
- **Request Body:**
```json
{
  "email": "admin@example.com"
}
```

* **Response:** `202 Accepted`. *(Security Note: Always return 202 even if the email is not found in the DB, to prevent malicious users from scanning for valid email addresses).*

### POST `/api/v1/public/auth/reset-password`

Verifies the OTP and updates the admin's password if valid. The backend must immediately delete the OTP record from the database upon a successful reset.

* **Request Body:**

```json
{
  "email": "admin@example.com",
  "otpCode": "849201",
  "newPassword": "NewSecurePassword123!"
}
```

* **Response:** `200 OK`. Returns `400 Bad Request` if the OTP is invalid or expired.

---

## 3. Admin Endpoints (Protected)

### POST `/api/v1/admin/auth/login`

Authenticates the administrator.

* **Request Body:** `{ "email": "admin@example.com", "password": "password123" }`
* **Response (200 OK):** `{ "token": "eyJhbGciOi..." }`

### POST `/api/v1/admin/apartments`

Creates a new apartment listing.

* **Request Body:** (Same structure as Apartment JSON object without ID)
* **Response:** `201 Created`.

### PUT `/api/v1/admin/apartments/{id}`

Updates an apartment's core text, status flags, pricing, or amenities.

* **Response:** `200 OK`.

### DELETE `/api/v1/admin/apartments/{id}`

Removes an apartment from the system. Returns `400 Bad Request` if there are active bookings linked to it.

### POST `/api/v1/admin/availabilities`

Allows the admin to explicitly block dates, open weeks, or set premium pricing for a range.

* **Request Body:**

```json
{
  "apartmentId": 1,
  "startDate": "2026-08-01",
  "endDate": "2026-08-08",
  "pricePerNight": 140.00,
  "status": "BLOCKED"
}
```

### GET `/api/v1/admin/bookings`
Fetches bookings for the admin dashboard timeline. Uses time-boxing (date ranges) instead of traditional pagination to ensure the UI calendar renders overlapping bookings correctly.
- **Query Parameters:**
  - `startDate` (Required): e.g., `2026-06-01`
  - `endDate` (Required): e.g., `2026-07-31`
  - `apartmentId` (Optional): To filter the timeline for a single property.
- **Response (200 OK):**
```json
[
  {
    "id": 102,
    "apartmentId": 1,
    "guestName": "Sarah Connor",
    "phone": "+34600999888",
    "startDate": "2026-06-15",
    "endDate": "2026-06-22",
    "status": "ACCEPTED"
  }
]
```

### POST `/api/v1/admin/bookings`
Allows the admin to manually insert a booking (e.g., from Airbnb or Booking.com). This automatically splits/updates the overlapping `Availabilities` to 'BOOKED'.
- **Request Body:**
```json
{
  "apartmentId": 1,
  "guestName": "Airbnb Guest",
  "email": "not-provided@airbnb.com",
  "phone": "N/A",
  "startDate": "2026-07-06",
  "endDate": "2026-07-14",
  "totalPrice": 850.00,
  "status": "ACCEPTED"
}
```
- **Response:** `201 Created`.

### PATCH `/api/v1/admin/bookings/{id}/status`

Accepts or rejects an incoming booking request.

* **Request Body:** `{ "status": "ACCEPTED" }` or `{ "status": "REJECTED" }`
* **Response:** `200 OK`. If accepted, backend should automatically generate/update an `Availability` block setting the status to `BOOKED` for those dates.

### GET `/api/v1/admin/reviews/pending`

Fetches direct submissions awaiting content moderation.

### PATCH `/api/v1/admin/reviews/{id}/approve`

Approves a pending comment, switching its status to `APPROVED` so it renders publicly.

---

## 4. Global Exception Handling
The application must use a `@RestControllerAdvice` to intercept errors and return a standardized JSON response. 

### Standard Error Format
All errors must return this exact JSON structure:
```json
{
  "timestamp": "2025-06-20T14:35:12.123Z",
  "path": "/api/v1/...",
  "status": 404,
  "error": "NOT_FOUND",
  "message": "Detailed error message",
  "code": "SPECIFIC_ERROR_CODE" 
}
```

### Custom Exceptions Mapping
Copilot must create the following custom exception classes and map them to their respective HTTP status codes:
- `BadRequestException` -> 400 Bad Request
- `UnauthorizedException` -> 401 Unauthorized
- `ForbiddenException` -> 403 Forbidden
- `ResourceNotFoundException` -> 404 Not Found
- `ConflictException` -> 409 Conflict
- `InternalServerErrorException` -> 500 Internal Server Error

---

## Copilot Implementation Instructions:
1. Generate the Spring Boot `@RestController` classes separating public and admin routes into distinct files.
2. Adhere strictly to the defined folder structure.
3. Implement the `@RestControllerAdvice` global exception handler first, ensuring the exact JSON error format is used.
4. Secure all paths containing `/admin/` using Spring Security filter chain configurations.
5. Create the `CommandLineRunner` seeder to initialize the primary admin account.
### Naming Conventions
- **Database:** Tables must be `snake_case` and plural (e.g., `apartment_images`). Columns must be `snake_case` and singular (e.g., `image_url`).
- **Java Classes:** Must use `PascalCase` in singular (e.g., `ApartmentImage`).
- **Java Attributes/Variables:** Must use `camelCase` (e.g., `imageUrl`).


