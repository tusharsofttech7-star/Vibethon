# RestroDesk — Simplification & Correction Plan

**Scope:** Employee-only Restaurant Reservation & Seating Management System (`Manager` and `Waiter` roles only) in `C:\Vibethon`.

---

## 1. Inspection Findings (Issues & Unnecessary Complexity)

1. **Customer-Facing Scope:** Existing app exposed public table browsing, customer registration (`/api/auth/register`), customer portal pages (`/customer/*`), and notification bell clutter — unnecessary since only Managers and Waiters operate the system.
2. **Guest Data Coupling:** Existing `reservations` and `waitlist_entries` required a `NOT NULL` `customer_id` foreign key to `users`, preventing employees from directly entering guest name & phone without creating user accounts.
3. **Role Naming & Compatibility:** Existing PostgreSQL `users` table enforces `users_role_check` (`CUSTOMER`, `STAFF`, `ADMIN`). Adding `MANAGER` and `WAITER` while keeping legacy `ADMIN`/`STAFF` compatibility preserves existing database records without breaking Hibernate enum loading.
4. **Navigation & Dashboard Bloat:** Too many split views (`DiagnosticsPage`, `NotificationsPage`, `AdminAnalyticsPage`, `AdminSettingsPage`, customer pages) and redundant cards. Needs a streamlined 7-page layout:
   `Dashboard`, `Reservations`, `Table Management`, `Live Seating`, `Walk-in`, `Waitlist`, `Staff Management` (Manager only).
5. **Missing Dedicated Employee Workflows:** Need a focused **Walk-in** immediate-seating workflow and a concise **Dashboard** summary endpoint (`totalTables`, `availableTables`, `occupiedTables`, `todaysReservations`, `waitingGuests`).

---

## 2. Correction Plan

### Step A — Simplify Frontend UI (First)
- Remove customer-only pages (`CustomerBrowsePage`, `CustomerReservationsPage`, `CustomerWaitlistPage`, `RegisterPage`) and extraneous pages (`NotificationsPage`, `DiagnosticsPage`, `AdminAnalyticsPage`, `AdminSettingsPage`).
- Streamline `Header` and `Sidebar` to 7 clean role-gated pages (`Staff Management` visible to Manager only) with consistent lucide-react icons, status badges, and responsive layout.
- Build/refine the 7 clean pages:
  1. `DashboardPage`: 5 KPI counters + quick today's reservations list.
  2. `ReservationsPage`: Search by guest name/phone, filter by date & status, create/edit/cancel modal, check-in/seat/complete/no-show actions.
  3. `TablesPage`: Table list with seating capacities, status updates for Waiter/Manager, Add/Edit/Retire for Manager.
  4. `LiveSeatingPage`: Clean visual floor layout (`AVAILABLE`, `RESERVED`, `OCCUPIED`, `CLEANING`), assign reserved/waiting guests to tables, complete dining sessions, mark clean tables available.
  5. `WalkInPage`: Guest name, phone, party size -> smart smallest-table suggestion -> immediate seating.
  6. `WaitlistPage`: Add waiting guest, display FIFO queue position, assign available table.
  7. `StaffManagementPage` (Manager only): Create and manage Waiter/Manager accounts.
- Update `LoginPage` for Manager & Waiter authentication only, preserving `axiosClient` automatic concurrent JWT refresh.

### Step B — Backend Adjustments (Preserving DB & Security)
- Preserve existing JWT access/refresh tokens, refresh rotation/revocation, BCrypt, Bucket4j rate limiting (`429`), and PostgreSQL data.
- Disable public `/api/auth/register` and block `CUSTOMER` login.
- Expand `Role` (`MANAGER`, `WAITER`, plus legacy `ADMIN`, `STAFF`, `CUSTOMER`) and safely relax `customer_id NOT NULL` + `users_role_check` via idempotent schema compatibility SQL (no data loss) + backfill `guest_name`/`guest_phone` on existing rows.
- Add `GET /api/staff/dashboard`, `GET /api/staff/walk-in/suggest`, `POST /api/staff/walk-in`, and update reservation/waitlist endpoints for direct `guestName` + `guestPhone` entry and search.
- Keep Waiter vs Manager permissions enforced in `SecurityConfig` and `@PreAuthorize` / controller routes.

### Step C — Verification & Docs
- Run `mvnd clean verify`, `npm run build`, live end-to-end API & UI checks for Manager and Waiter workflows, and update `README.md` & `PROMPTS.md`.
- Do NOT execute any git commands (`git add`, `git commit`, `git push`).
