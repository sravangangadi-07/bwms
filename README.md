# Business Web Management System (BWMS)
Web system for a business that supplies provisions, fruits and milk to government hostels through tenders. It replaces Excel sheets and paper records.

**Architecture:** React (Vite) -> REST/JSON -> Spring Boot (Controller -> Service -> Repository) -> Spring Data JPA/Hibernate -> MySQL. Security: Spring Security, BCrypt, JWT.

## Run on Windows
1. Install JDK 17+, Maven 3.9+, MySQL 8, Node.js 18+.
2. Edit `backend/src/main/resources/application.properties` (MySQL password, JWT secret).
3. Backend: `cd backend` then `mvn spring-boot:run` (creates database, tables and the admin user).
4. Frontend: `cd frontend`, `npm install`, `npm run dev`, then open http://localhost:5173.
5. Login `admin` / `Admin@123`, then change the password under Change Password.
6. Tests: `cd backend` then `mvn test`.

## Modules
Authentication, Dashboard, Products and Categories, Hostels, Tenders, Rates and Rate History, Supplies, Bills, Receipt confirmation, Monthly billing and Batch print, Reports (print, PDF, Excel), Business Settings, User Management.

## Project review guide
**Database (MySQL, normalised):** users, business_profile, product_categories, products, hostels, tenders, tender_items, rate_history, supplies, supply_items, bills, bill_items. Foreign keys, unique keys, CHECK constraints and indexes are in `schema.sql`. A tender has many items; a bill has many bill items; a supply item stores the rate used.

**Rate history:** a new rate never overwrites the old one. The old row gets an end date, and a new row is added. The rate for a date is found by a date-range query (tender-specific rate first, then the general rate). Supply items and bill items store the rate used, so old records never change.

**Billing logic:** Amount = Quantity x Rate. A bill can be created before the hostel confirms receipt. `billed_quantity`, `rate` and `amount` are written once. Receipt entry writes only `received_quantity`, the date, the receiver and the status (Pending, Received, Partially Received). The difference (billed - received) is calculated, never stored. The signed paper bill remains the legal proof.

**Monthly billing:** one bill per active tender from the month's unbilled supplies, in one transaction (all or nothing). A supply linked to a bill cannot be billed again or deleted.

**Tender usage:** supplied quantity per product against tender quantity; a warning at 90% and above.

**Security:** BCrypt password hashing. Login returns a JWT that React sends with each request. ADMIN: users, business settings, rates, deletes. STAFF: daily work (supplies, bills, receipts, reports). Admin safeguards: you cannot disable or demote yourself, and the last active admin cannot be removed.

**REST APIs:** `/api/auth`, `/users`, `/account`, `/products`, `/categories`, `/hostels`, `/tenders`, `/rates`, `/supplies`, `/bills`, `/reports/{type}?format=json|pdf|excel`, `/dashboard/summary`, `/business-profile`.

**Why these technologies:** Spring Boot gives layered structure, validation and security; JPA maps tables to Java objects; MySQL fits relational billing data with strict rules; React gives reusable components and fast pages; JWT keeps the REST API stateless.

**Demo order:** login, business settings, categories and products, hostel, rates, tender, supply, bill, print, receipt with a shortage, monthly billing, batch print, dashboard, reports and exports, user management.
