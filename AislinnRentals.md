# Web pisos

## 1. Users management

**Two types of users**:

1. **Public user (visitor / guest)**
    - No registration
    - Can:
        - See apartments
        - See availability of each appartment (calendar)
        - See prices of each appartment for these range of dates and the price by night (weekly in summer)
        - Make a **booking request** (only then you ask for personal data, and you save some important info for the administrator)
        - See contact info for long stays, and can contact by email and by phone.
2. **Admin (your parents)**
    - Login required, by accesing to the url `/admin`
    - Can:
        - Create / edit apartments, like the description, the images, the order of the images…
        - Change apartment **status** (rent / for sale).
        - Upload & delete images, obviously.
        - Edit descriptions & amenities (i think that would be nice to be like a selector because then in the appartment file the client would see like logos not only description).
        - Manage calendars (availability by week), the administrator can put some days avaliables or not depends on the administrator’s interests.
        - Block weeks, like put a minimun week distance that the client can book, less than x is impossible or something like this.
        - See all bookings & customer info
        - Reject bookings.

This separation is done through **roles and permissions**, not by different websites.

---

## 2. Rights separation (this is the key concept)

### Use **Role-Based Access Control (RBAC)**

You only need **2 roles**:

| Role | Description |
| --- | --- |
| `PUBLIC` | Everyone who is not logged in |
| `ADMIN` | My parents |

### How it works conceptually

- The **backend** checks:
    - “Is this user an admin?”
    - If **yes** → allow editing
    - If **no** → read‑only or booking request only

This is **not done in the frontend only** (very important).

---

## 3. Authentication (admin only)

You do **NOT** need users to register.

### Minimal approach:

- Only admins have accounts
- Login with:
    - Email
    - Password

Once logged in:

- Backend returns a **session** or **JWT token**
- Every admin request includes this token

Example logic (conceptual):

IF request has valid admin token:

allow admin action

ELSE:

reject (403 Forbidden)

---

## 4. What the PUBLIC website does

### Apartments page

- List of apartments
- Each apartment has:
    - Photos
    - Short description
    - Amenities
    - Current status:
        - Short‑term rental
        - Long‑stay
        - For sale

An appartment could be in the Short-term rental and in long-stay at the same time.

---

### Availability logic (important)

### Summer (weekly rentals)

- Calendar shows **weeks**
- Each week is:
    - Available
    - Booked
    - Blocked by admin

### Non‑summer (long stays)

- No online booking
- Show:
    - “Contact us for long stay”
    - Phone / email
- Maybe:
    - Available from date X

Summaricing not automating long‑stay contracts.

---

### Booking flow (summer)

1. User selects:
    - Apartment46
    - Week(s)
2. Website asks for:
    - Name
    - Email
    - Phone
3. Admin:
    - Can rejects at the firsts 2 days after the book
4. System:
    - Confirms or frees the week

---

## 5. Admin panel

You will build **one admin dashboard**, separate from public pages.

### Admin capabilities

### Apartment management

- Create apartment
- Edit:
    - Title
    - Description
    - Amenities
    - Images
- Change status:
    - Rent
    - Long stay
    - For sale

This is just a **field in the database**, not a new website.

---

### Calendar management

Each apartment has its own calendar.

Admins can:

- Mark weeks as:
    - Available
    - Booked
    - Blocked (maintenance, personal use)
- See:
    - Who is staying
    - Contact details
    - Dates

Think of it like a **table + calendar view**.

---

### Booking table

A simple table is enough:

| Apartment | Guest | Dates | Status | Actions |
| --- | --- | --- | --- | --- |
| Apt 1 | John Doe | Jun 1–8 | Pending | Accept / Reject |

---

## 6. Data model (simplified)

You don’t need to implement this now, but this helps mentally.

### Apartment

id

title

description

status (rent / long_stay / for_sale)

### Availability

apartment_id

start_date

end_date

status (available / booked / blocked)

### Booking

apartment_id

guest_name

email

phone

start_date

end_date

status (pending / accepted / rejected)

### Admin user

email

password_hash

role = ADMIN

---

## 9. What I recommend you build FIRST

1. Public apartment list ✅
2. Apartment detail page ✅
3. Admin login ✅
4. Admin apartment editor ✅
5. Availability calendar (weekly) ✅
6. Booking workflow ✅

Ignore payments initially — you can add later.

---

# 1. Database choice (this is the foundation)

### Recommendation: **PostgreSQL (Relational DB)**

Relational DBs are **made for this**.

❌ NoSQL would:

- Make date logic harder
- Increase bug risk
- Not reduce cost or complexity here

---

### Why PostgreSQL over MySQL / Oracle?

| Database | Verdict | Reason |
| --- | --- | --- |
| **PostgreSQL** | ✅ **Best choice** | Free, powerful, great date handling, JSON if needed |
| MySQL | ✅ Acceptable | Slightly weaker with date & constraints |
| Oracle DB | ❌ Overkill | Expensive, heavy, unnecessary |
| MongoDB | ❌ Bad fit | Weak for booking & calendar logic |

PostgreSQL gives you:

- `DATE`, `RANGE`, constraints
- Transactions
- Strong integrity
- Free forever

**Hosting**: free tiers exist (see section 5).

---

# 2. Backend technology

### Why Spring Boot?

- Strong **security model** (RBAC)
- Maturity
- Excellent with PostgreSQL
- Clean admin authorization
- Long‑term maintainability
- You already know it ✅

You will need:

- Spring Web
- Spring Security
- JPA / Hibernate
- JWT authentication (admin only)

### Backend responsibility summary

Spring Boot will:

- Serve REST API
- Protect admin endpoints
- Manage availability logic
- Prevent double bookings
- Store bookings & guests
- Expose **clean APIs** to frontend

---

# 3. Frontend framework

### **React (with Vite)**

### Why React?

- Huge ecosystem
- Perfect for dashboards
- Calendar libraries
- Long‑term relevance
- Flexible (public site + admin panel)
- More control than Angular for this size

You can build:

- Public pages
- Booking forms
- Admin dashboard
- Calendar view

All inside ONE frontend app.

# 4. Authentication & roles

Simple and secure:

- **Only admins authenticate**
- JWT tokens
- Role check on backend

No user registration at all.

Frontend does **NOT** decide security — backend does.

---

# 5. Hosting & infrastructure (LOW COST)

Here is the **best cost‑efficient setup** in 2026

---

### What you get for FREE:

- 2 Compute VMs
- PostgreSQL possible
- Public IP
- Always‑free tier
- No credit card cost after setup

I can host:

- Backend
- Frontend
- Database

All for **0 € / month**.

# 6. Deployment architecture (simple)

```
[ React Frontend ]
        |
        v
[ Spring Boot API ]
        |
        v
[ PostgreSQL DB ]
```

### Deployment method

- Docker for backend
- Nginx:
    - Serve frontend
    - Reverse proxy to Spring Boot
- HTTPS (Let’s Encrypt)

Clean, standard, scalable.

---

# 7. Tech stack summary

### Stack

| Layer | Technology |
| --- | --- |
| Database | PostgreSQL |
| Backend | Spring Boot |
| Auth | JWT + Spring Security |
| Frontend | **React (Vite)** |
| Hosting | Oracle Cloud Free Tier |
| Web server | Nginx |
| Deployment | Docker |

# 8. Cost estimate

| Item | Cost |
| --- | --- |
| Hosting | €0 |
| Domain | ~10 €/year |
| SSL | €0 |
| Maintenance | Your time |

This is about as cheap AND professional as it gets.