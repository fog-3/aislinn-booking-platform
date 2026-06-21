# 🏖️ Aislinn Rentals | Full-Stack Property Management Platform

> A custom-built, end-to-end property management and booking system designed for a boutique family rental business in Southern Spain. 

## The "Why"
Managing multiple rental properties across different platforms often leads to double-bookings, messy calendars, and high commission fees. I built **Aislinn Rentals** to solve a real-world business problem: creating a centralized source of truth for property availability, capable of handling both short-term summer bookings and long-term winter leases, with zero ongoing hosting costs.

## Tech Stack
This project is built using a modern, scalable monorepo architecture.

**Backend (REST API):**
* **Java 21 & Spring Boot 4**
* **Spring Security & JWT** (Custom Role-Based Access Control)
* **Spring Data JPA & Hibernate**

**Frontend (Client & Admin Panel):**
* **React (Vite)**
* **Axios** (API integration)
* **CSS/Tailwind** (Custom responsive design)

**Database & Infrastructure:**
* **PostgreSQL** (Relational data, date-range constraints)
* **Docker & Docker Compose** (Containerization)
* **Oracle Cloud (IaaS)** (Zero-cost deployment via ARM instances)
* **Nginx** (Reverse proxy & static file serving)

---

## Key Features

* **Dual-State Booking Logic:** Seamlessly handles weekly short-term rentals (with integrated payment hooks) and long-term lease inquiries depending on the active season.
* **Custom Admin Authentication & OTP:** A fully bespoke JWT-based auth system with no public user registration, featuring a secure 6-digit One-Time Password (OTP) email recovery flow.
* **Time-Boxed Gantt Calendar:** An interactive dashboard calendar that fetches data via time-boxing (fetching only relevant overlapping dates) rather than standard pagination, ensuring smooth performance.
* **Automated Data Seeding:** Utilizes Spring's `CommandLineRunner` to securely bootstrap the initial administrator account upon the first deployment.

---

## Technical Highlight: Transactional Availability Splitting
**The Challenge:** When an administrator opens a 30-day block of availability, and a guest books a 7-day stay directly in the middle of it, the database cannot simply update the original row. 
**The Solution:** I implemented an `@Transactional` service layer in Spring Boot that intercepts accepted bookings. It safely deletes the original availability block and dynamically calculates and inserts up to three new localized date blocks (Before Booking, The Booking, After Booking) to prevent overlapping state corruption and double-bookings.

---

## 📂 Repository Structure (Monorepo)

```text
aislinn-rentals/
├── backend/                   # Spring Boot REST API
│   ├── src/main/java/...      # Controllers, Services, Security, JPA Models
│   ├── src/main/resources/    # application.properties
│   └── pom.xml
│
├── frontend/                  # React Vite Application
│   ├── src/                   # Components, Pages, Hooks, API services
│   ├── public/
│   └── package.json
│
├── docker-compose.yml         # Local development orchestrator
└── README.md
```

## Local Setup & Development

### Prerequisites

* Java 21+
* Node.js v20+
* Docker & Docker Compose

### Running the Application

1. **Clone the repository:**
```bash
git clone [https://github.com/yourusername/aislinn-rentals.git](https://github.com/yourusername/aislinn-rentals.git)
cd aislinn-rentals
```


2. **Start the Database (PostgreSQL):**
```bash
docker-compose up -d db
```


3. **Start the Backend (Spring Boot):**
```bash
cd backend
./mvn spring-boot:run
```


4. **Start the Frontend (React):**
```bash
cd ../frontend
npm install
npm run dev

```


5. **Access the App:**
* Public Facing: `http://localhost:5173`
* Admin Dashboard: `http://localhost:5173/admin`
* API Backend: `http://localhost:8080/api/v1/...`



---

*Designed and developed by Fernando Osuna Granados.*

```

***

### A Quick Tip Before You Push
When you set up your project locally, create a `docker-compose.yml` at the absolute root of the project that just spins up a PostgreSQL image. That way, anyone reviewing your code (or you, working from a different machine) can just run `docker-compose up` and immediately start working on the Spring Boot code without having to install Postgres manually.