# RestroDesk — Restaurant Reservation & Seating Management System

A clean, modern **Employee Restaurant Management System** built with **Spring Boot 3.3.5 (Java 22)**, **React 18 (Vite)**, and **PostgreSQL**, tailored for **Managers** and **Waiters**.

---

## Core Capabilities

- **Dedicated Home & Employee Login:** Clean RestroDesk landing page (`/`, `/home`) linking directly to the employee portal (`/login`). Public customer registration and customer login are disabled.
- **Role-Based Security & Rate Limiting:** JWT access tokens, SHA-256 hashed refresh-token rotation with reuse detection, BCrypt password hashing, `MANAGER` and `WAITER` role authorization, and **Bucket4j** API rate limiting (`HTTP 429`).
- **Smart Table Allocation:** Automatically recommends and assigns the smallest suitable available table while preventing overlapping bookings and double-booking via PostgreSQL `SELECT ... FOR UPDATE` row locking inside `@Transactional` boundaries.
- **7 Operational Screens:**
  1. **Dashboard:** Total, available, and occupied tables, today's reservations, waiting guests, Floor Occupancy Donut Chart, 7-Day Trend / Peak Hours Bar Chart, and today's schedule.
  2. **Reservations:** View, create, edit, cancel, check-in, seat, complete, and search reservations by guest name, phone, confirmation code, or table with date/status filters.
  3. **Table Management:** View tables and seating capacities, update real-time table statuses (`AVAILABLE`, `RESERVED`, `OCCUPIED`, `CLEANING`), and (Manager only) add/edit/retire tables.
  4. **Live Seating:** Visual floor layout with color-coded statuses, guest assignment, walk-in seating, session completion (`CLEANING`), and cleaning reset (`AVAILABLE`).
  5. **Walk-in:** Fast host-stand form (`guestName`, `guestPhone`, `partySize`) with live smallest-table suggestion and immediate seating.
  6. **Waitlist:** Add waiting parties with live FIFO queue position (`#1`, `#2`, ...) and one-click table assignment.
  7. **Staff Management (Manager Only):** Create and manage Waiter and Manager accounts, roles, and active status.

---

## Prerequisites

- **Java:** 22.0.1
- **Build Tool:** `mvnd` (Maven Daemon)
- **Node.js & npm:** Node 22+ and npm
- **PostgreSQL:** Running on `localhost:5433` with database `Vibethon`

---

## Database Configuration

Configured in `backend/src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5433/Vibethon
spring.datasource.username=postgres
spring.datasource.password=root
spring.jpa.hibernate.ddl-auto=update
spring.jpa.open-in-view=false
```

---

## Demo Employee Accounts

| Role | Email | Password | Permissions |
| :--- | :--- | :--- | :--- |
| **Manager** | `manager@restrodesk.com` | `Manager@123` | Full access (all pages + Add/Edit/Retire Tables + Staff Management) |
| **Waiter** | `waiter@restrodesk.com` | `Waiter@123` | Home, Dashboard, Reservations, Table Statuses, Live Seating, Walk-in, Waitlist |

*(Existing legacy `admin@seatflow.com` / `Admin@123` and `staff@seatflow.com` / `Staff@123` accounts remain preserved and work with Manager and Waiter permissions respectively.)*

---

## Build & Run Commands

### Backend (`http://localhost:8080`)

```powershell
cd C:\Vibethon\backend
mvnd clean verify
mvnd spring-boot:run
```

### Frontend (`http://localhost:5173`)

```powershell
cd C:\Vibethon\frontend
npm install
npm run build
npm run dev
```

---

## REST API Endpoints

### Health & Connectivity (Public)
- `GET /api/health` — Combined application & PostgreSQL health
- `GET /api/health/db` — Direct PostgreSQL + JPA health check

### Authentication
- `POST /api/auth/login` — Employee login (`MANAGER` / `WAITER`)
- `POST /api/auth/refresh` — Rotate refresh token and issue a fresh token pair
- `POST /api/auth/logout` — Revoke refresh token family
- `GET /api/auth/me` — Current authenticated employee profile

### Reservations, Walk-in & Dashboard (`WAITER`, `MANAGER`)
- `GET /api/staff/dashboard` — Live KPI summary, chart metrics & today's active schedule
- `GET /api/staff/reservations` — Paginated search (`search`, `date`, `status`, `page`, `size`)
- `POST /api/reservations` — Create guest reservation (smart smallest-table allocation when `tableId` omitted)
- `PUT /api/reservations/{id}` — Edit confirmed reservation
- `POST /api/reservations/{id}/cancel` — Cancel reservation
- `POST /api/staff/reservations/{id}/check-in` — Check in guest (`CHECKED_IN`)
- `POST /api/staff/reservations/{id}/seat` — Seat guest (`SEATED`, table -> `OCCUPIED`)
- `POST /api/staff/reservations/{id}/complete` — Complete dining session (`COMPLETED`, table -> `CLEANING`)
- `POST /api/staff/reservations/{id}/no-show` — Mark no-show (`NO_SHOW`)
- `GET /api/staff/walk-in/suggest?partySize=N` — Suggest smallest available table for immediate walk-in
- `POST /api/staff/walk-in` — Seat walk-in party immediately

### Tables & Availability (`WAITER`, `MANAGER`)
- `GET /api/tables` — List active tables (`zone`, `status`, `minCapacity`)
- `GET /api/tables/availability?date=YYYY-MM-DD&time=HH:mm&partySize=N` — Slot availability & smart recommendation
- `PATCH /api/staff/tables/{tableId}/status` — Update table status (`AVAILABLE`, `RESERVED`, `OCCUPIED`, `CLEANING`)

### Waitlist (`WAITER`, `MANAGER`)
- `GET /api/staff/waitlist` — Paginated FIFO waitlist queue
- `POST /api/waitlist` — Add waiting guest
- `POST /api/staff/waitlist/{id}/assign` — Assign available table and seat/notify guest
- `PATCH /api/staff/waitlist/{id}/status` — Update waitlist status
- `POST /api/waitlist/{id}/cancel` — Cancel waitlist entry

### Manager Administration (`MANAGER` Only)
- `GET /api/admin/tables` / `POST /api/admin/tables` / `PUT /api/admin/tables/{id}` / `DELETE /api/admin/tables/{id}` — Manage tables & floor layout
- `GET /api/admin/staff` / `POST /api/admin/staff` / `PATCH /api/admin/staff/{id}/status` / `PATCH /api/admin/staff/{id}/role` — Manage employee accounts
