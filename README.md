# Restaurant Table Reservation and Menu Management System

A full-stack academic project built with Angular, Spring Boot and MySQL, following the L&T activity brief.

## Features
- Dashboard with daily reservations and table occupancy
- CRUD for MenuCategory, MenuItem, DiningTable, Customer and Reservation
- Search/filter lists in the Angular UI
- Reservation availability checking, seating-capacity validation and overlap prevention
- Cancellation by status (cancelled reservations remain in history)
- REST API with validation and meaningful HTTP status codes
- MySQL persistence, Postman collection and SQL sample data

## Stack
- Angular 21.2 / TypeScript / standalone components / Router / HttpClient / Reactive Forms
- Java 17+ / Spring Boot 3.5.16 / Spring Data JPA / Bean Validation
- MySQL 8+

## Prerequisites
Install JDK 17+, Maven 3.6.3+, Node.js 22.12+ and MySQL 8+. Angular 21 supports Node.js 20.19+, 22.12+ or 24; see https://angular.dev/reference/versions.

## 1. Database
1. Start MySQL.
2. Run `database/schema.sql` in MySQL Workbench.
3. Update `restaurant-backend/src/main/resources/application.properties` with your MySQL username/password. Prefer environment variables for credentials.
4. Optional: run `database/sample-data.sql` after the backend creates the tables, or use the app to create records.

## 2. Backend
```bash
cd restaurant-backend
mvn spring-boot:run
```
Backend: http://localhost:8080
Health: http://localhost:8080/api/health

## 3. Frontend
In a second terminal:
```bash
cd restaurant-frontend
npm install
npm start
```
Frontend: http://localhost:4200

If you prefer Angular CLI: `npm install -g @angular/cli` then `ng serve`.

## 4. Demo workflow
1. Create a menu category and menu items.
2. Create dining tables with capacities and sections.
3. Register a customer.
4. Open Reservations, choose date/time/guest count and click Check availability.
5. Choose an available table and create the reservation.
6. Try a second overlapping booking for the same table: the backend should reject it with HTTP 409.
7. Cancel the reservation; it should no longer block availability.

## REST API overview
- `/api/menu-categories`
- `/api/menu-items`
- `/api/dining-tables`
- `/api/customers`
- `/api/reservations`
- `GET /api/reservations/availability?date=2026-11-28&startTime=19:00&endTime=20:00&guestCount=2`
- `PATCH /api/reservations/{id}/status?status=CANCELLED`
- `GET /api/dashboard/summary`

Each main resource supports GET list, GET by ID, POST, PUT and DELETE. For menu categories/items/tables/customers, DELETE removes the record if no protected relationship prevents it. Reservations use status-based cancellation; DELETE is intentionally not exposed for reservations.

## Important notes
- The five persistent business entities are MenuCategory, MenuItem, DiningTable, Customer and Reservation.
- Reservation overlap uses half-open intervals: an existing booking ending at 20:00 does not conflict with a new booking beginning at 20:00.
- Only CONFIRMED and CHECKED_IN reservations block availability. CANCELLED and COMPLETED do not.
- This is an academic demo. Authentication/authorization and production deployment are outside the supplied project scope.
- Do not commit database passwords. Change the local credentials before running.

## Submission evidence
Capture the eight screenshots required by the L&T brief and save them under `screenshots/`: setup, dashboard, create, read/list, update, delete/status, Postman API and MySQL database evidence. The folder contains a checklist file to guide capture.
