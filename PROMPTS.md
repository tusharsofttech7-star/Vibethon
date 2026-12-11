# SeatFlow — Prompt Log

## Prompt 1 — Initial Full-Stack Foundation

Act as a Senior Full-Stack Engineer. Set up a clean, reusable full-stack project in `C:\Vibethon`.


## 1. Scope

Perform ONLY:
- Spring Boot backend setup.
- React frontend setup.
- PostgreSQL database connection.
- Basic frontend-to-backend API integration.
- Project configuration and documentation.

**Do NOT implement authentication, JWT, refresh tokens, rate limiting, login, registration, roles, or business-specific functionality now.** These will be implemented later after receiving the actual competition problem statement.

## 2. Environment

- Project: `C:\Vibethon`
- Java: 22.0.1
- Spring Boot: 3.3.5
- Build tool: `mvnd` (never use `mvn`)
- Node.js and npm
- PostgreSQL: localhost:5433
- Database: `vibethon`
- Username: `postgres`
- Password: `root`
- Backend port: 8080
- Frontend port: 5173

The PostgreSQL database already exists. **Never create, drop, reset, rename, or delete the database or its existing data.**

## 3. Backend Setup

Use:
- Spring Boot 3.3.5
- Java 22
- Spring Web
- Spring Data JPA
- PostgreSQL Driver
- Spring Validation
- Lombok

Base package: `com.stark.vibeathon`

Create a clean layered structure:

- config
- controller
- service
- service.impl
- repository
- entity
- dto
- exception

Requirements:
- Configure PostgreSQL connectivity.
- Use constructor injection.
- Configure JPA and Hibernate.
- Add a database health-check API.
- Add a simple test API.
- Configure CORS for `http://localhost:5173`.
- Implement centralized exception handling.
- Keep the architecture clean and ready for future modules.

Use this exact database configuration:

    spring.datasource.url=jdbc:postgresql://localhost:5433/vibethon
    spring.datasource.username=postgres
    spring.datasource.password=root
    spring.jpa.hibernate.ddl-auto=update
    spring.jpa.open-in-view=false

Do not change the database name or connection port.

## 4. Frontend Setup

Use:
- React
- Vite
- JavaScript
- Axios
- React Router
- lucide-react
- Plain CSS

Create:
- Clean application layout.
- Header and sidebar.
- Home/dashboard placeholder.
- Reusable UI components.
- Centralized Axios configuration.
- Backend API connectivity test.
- Loading and error states.
- Responsive design.

Do not implement login, registration, authentication, protected routes, or token handling.

## 5. Project Documentation

Create these files in the project root:

- `PROMPTS.md` – Save this complete prompt verbatim.
- `PLAN.md` – Document setup tasks and mark business-specific requirements as pending.
- `README.md` – Include prerequisites, project structure, database configuration, and run commands.
- `.gitignore` – Exclude node_modules, target, dist, IDE files, logs, and local environment files.

Never ignore `PROMPTS.md`, `PLAN.md`, or `README.md`.

## 6. Build and Run

Backend:

    mvnd clean verify
    mvnd spring-boot:run

Frontend:

    npm install
    npm run build
    npm run dev

Keep both applications running simultaneously.

Verify:

- Backend: `http://localhost:8080`
- Frontend: `http://localhost:5173`
- Database connectivity through the backend health endpoint.
- Frontend-to-backend API communication.

Use `curl.exe` for HTTP testing.

Fix all compilation, dependency, and runtime errors.



## 8. Final Report

Provide:
- Created project structure.
- Backend and frontend URLs.
- Exact run commands.
- PostgreSQL connection status.
- API testing results.
- Any remaining issues.

---

## Prompt 2 — Master Implementation Prompt (SeatFlow)

# MASTER IMPLEMENTATION PROMPT – SEATFLOW

Build a complete, production-quality **Smart Restaurant Reservation and Seating Management System** based on the problem statement:

"Design a solution to improve restaurant table reservations and seating management."

## Existing Project Setup
- Project: `C:\Vibethon`
- Backend: Spring Boot 3.3.5, Java 22, Maven Daemon (`mvnd`)
- Frontend: React + Vite + JavaScript
- Database: PostgreSQL
- Database name: `vibethon`
- Backend port: 8080
- Frontend port: 5173

Preserve the existing setup and database configuration. Do not recreate the project or delete existing data.

## Core Requirements

Implement these modules:

1. **Authentication:** Customer, Restaurant Admin, and Staff roles. JWT access and refresh tokens, refresh-token rotation/revocation, BCrypt password hashing, role-based authorization, and Bucket4j API rate limiting with HTTP 429 responses.

2. **Customer Reservations:** Registration/login, browse restaurant tables and availability, select date/time and party size, create reservations, view booking history, modify or cancel reservations.

3. **Table Management:** Create and manage tables, table numbers, seating capacities, floor layout, and statuses (AVAILABLE, RESERVED, OCCUPIED, CLEANING).

4. **Smart Table Allocation:** Automatically recommend the smallest suitable available table for a party. Prevent overlapping reservations and double booking using proper database transactions and concurrency-safe validation.

5. **Waitlist:** Allow customers to join a waiting list when tables are unavailable. Staff can assign newly available tables and update queue status.

6. **Staff Dashboard:** Manage reservations, check-in customers, seat guests, mark tables occupied, complete dining sessions, and update cleaning status.

7. **Admin Dashboard:** Manage restaurant settings, staff, tables, reservations, and reports. Show total bookings, occupancy, cancellations, and no-shows.

8. **Notifications:** Provide booking confirmation and status updates. Use in-app notifications or a practical demo-ready notification approach.

## Technical Requirements

- Follow clean Spring Boot layered architecture: Controller, Service, Repository, Entity, DTO, Config, Exception.
- Use DTOs, validation, global exception handling, and consistent REST APIs.
- Design normalized database tables with appropriate indexes and relationships.
- Use transactions and concurrency-safe reservation checks.
- Use pagination for large datasets.
- React should have separate customer, staff, and admin interfaces with protected routes.
- Use Axios with automatic JWT refresh and handle concurrent refresh requests safely.
- Create a modern, responsive restaurant-management UI with clear table status indicators, dashboard charts, and a visual floor plan.
- Use loading states, error handling, and form validation.

## Performance and Quality

- Optimize database queries and avoid N+1 queries.
- Prevent duplicate API calls and unnecessary frontend renders.
- Use debounced search and pagination where appropriate.
- Avoid unnecessary dependencies and complex implementations.
- Ensure the application builds and runs correctly.

## Execution Instructions

1. First inspect the existing backend, frontend, and database configuration.
2. Create a short implementation plan in `PLAN.md`.
3. Implement the complete backend and database.
4. Implement the complete frontend and integrate all APIs.
5. Test the complete customer-to-staff reservation workflow.
6. Test authentication, authorization, table allocation, overlapping bookings, waitlist, and error cases.
7. Run `mvnd clean verify` and `npm run build`; fix all errors.
8. Verify the backend, frontend, and PostgreSQL integration.
9. Update `README.md` with setup instructions, features, credentials for demo accounts, and API details.
10. Update `PROMPTS.md` with this complete prompt verbatim.

Make sensible assumptions without asking questions. Prioritize a working end-to-end application over unnecessary complexity. Do not leave placeholder buttons, incomplete APIs, or fake functionality. Do not claim tests passed unless they actually pass.

## Final Git Delivery

After successful implementation and verification, execute Git delivery as the final stage using one `git add .`, followed by a meaningful commit and push to the existing `main` branch. Preserve existing remote history. Never force-push. Report the commit and push result.


---

## Prompt 3 — Existing Project Correction (Employee-Only Simplification)

# EXISTING PROJECT CORRECTION – RESTAURANT MANAGEMENT SYSTEM

Act as a Senior Full-Stack Engineer and UI/UX Designer.

My existing project is already set up in `C:\Vibethon`.

**IMPORTANT: Do not recreate the project. Inspect and improve the existing code. check existing prompt .**

## 1. Existing Setup

- Backend: Spring Boot 3.3.5, Java 22.
- Frontend: React + Vite.
- Database: PostgreSQL.
- Database: `vibethon`.
- Backend port: 8080.
- Frontend port: 5173.

Backend, frontend, database connection, and initial UI are already completed.

Preserve existing working functionality and database data.

## 2. Main Objective

Simplify the existing Restaurant Reservation and Seating Management application.

This application is ONLY for hotel/restaurant employees.

Users:
- Manager
- Waiter

There is NO customer login, customer registration, citizen portal, or customer-facing application.

Waiters and managers enter guest information themselves.

## 3. Simplify the UI

Redesign the existing UI to make it:

- Modern and professional.
- Simple and easy to understand.
- Clean and visually attractive.
- Easy for waiters to operate quickly.
- Responsive on desktop and mobile.
- Consistent across all pages.

Avoid complicated navigation, unnecessary cards, excessive colors, oversized dashboards, and crowded tables.

Use a consistent sidebar, top navigation, simple forms, clear status badges, and lucide-react icons.

## 4. Simplify Application Pages

Keep only these essential pages:

1. **Dashboard**
   - Total tables.
   - Available tables.
   - Occupied tables.
   - Today's reservations.
   - Waiting guests.

2. **Reservations**
   - View reservations.
   - Create reservation.
   - Edit reservation.
   - Cancel reservation.
   - Search by guest name or phone.
   - Filter by date and status.

3. **Table Management**
   - View tables.
   - Add/edit tables.
   - Show seating capacity.
   - Update table status.

4. **Live Seating**
   - Simple visual table layout.
   - Available, Reserved, Occupied, and Cleaning statuses.
   - Assign guests to tables.
   - Complete dining sessions.

5. **Walk-in**
   - Enter guest name and party size.
   - Suggest an available table.
   - Assign table immediately.

6. **Waitlist**
   - Add waiting guests.
   - Show queue position.
   - Assign an available table.

7. **Staff Management**
   - Manager only.
   - Create and manage waiter accounts.

## 5. Business Logic Corrections

- Automatically suggest the smallest suitable available table.
- Prevent overlapping reservations.
- Prevent double booking.
- Allow waiters to manage guest reservations.
- Update table status after seating.
- Make tables available again after dining and cleaning.
- Support walk-in guests.
- Support waiting lists.
- Enforce Manager and Waiter permissions.

Keep JWT authentication, refresh tokens, BCrypt, and Bucket4j rate limiting if already implemented. Fix existing problems rather than replacing working security code.

## 6. Backend Corrections

Inspect existing entities, DTOs, services, repositories, and controllers.

- Remove duplicate or unnecessary code.
- Keep controllers simple.
- Keep business logic in services.
- Use validation and centralized exception handling.
- Optimize database queries.
- Preserve existing database tables and records.
- Fix broken APIs and frontend/backend mismatches.
- Avoid unnecessary new dependencies.

Do not rewrite working backend modules without a clear reason.

## 7. Frontend Corrections

- Inspect all existing pages and components.
- Remove unnecessary UI elements.
- Simplify forms and navigation.
- Make buttons and actions functional.
- Use reusable components.
- Improve spacing, typography, colors, and table layouts.
- Add clear loading, empty, and error states.
- Ensure all pages use real backend data.
- Remove dummy data and fake functionality.
- Fix console errors and API integration problems.

## 8. Execution Instructions

1. Inspect the entire existing project.
2. Identify unnecessary complexity and existing issues.
3. Prepare a short correction plan in PLAN.md.
4. Simplify the frontend UI first.
5. Correct backend functionality only where required.
6. Verify database connectivity and preserve existing data.
7. Test all important employee workflows.
8. Run backend and frontend builds.
9. Fix all errors.
10. Update README.md and PROMPTS.md.

Prioritize simplicity, usability, working functionality, and performance.

Do not add unnecessary features or redesign the application into a complicated enterprise system.

## 9. Git Instructions

Do NOT execute:
- git add
- git commit
- git push

Do not change branches or remotes. I will handle Git manually.

## Final Goal

Transform the existing application into a simple, professional, fast restaurant management system that hotel managers and waiters can operate easily.

**Do not rebuild from scratch. Do not break working functionality. Inspect first, simplify second, test everything last.**


---

## Prompt 4 — Home Page, Color Refresh, and RestroDesk Rebrand

make home page and changed ui colour again. and changed seatFlow to RestroDesk
