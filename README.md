# Govind Store — Backend (ecommerce-multivendor)

Multi-vendor e-commerce backend built with Spring Boot, Spring Security, and MySQL. Supports customer, seller, and admin roles, JWT authentication with OTP-based signup/login, product catalog, cart, wishlist, orders, and Razorpay/Stripe payment integration.

## Tech Stack

- Java 17+ / Spring Boot
- Spring Security + JWT
- Spring Data JPA / Hibernate
- MySQL
- Razorpay & Stripe (payments)
- Spring Mail (OTP delivery via email)
- Maven

## Prerequisites

- JDK 17 or later
- Maven (or use the included `mvnw` / `mvnw.cmd` wrapper)
- MySQL Server running locally (or accessible remotely)
- A Gmail account with an [App Password](https://myaccount.google.com/apppasswords) generated (for sending OTP emails)
- A Razorpay account with test-mode API keys ([dashboard.razorpay.com](https://dashboard.razorpay.com/))

## Setup

### 1. Create the database

```sql
CREATE DATABASE multivendor_ecommerce;
```

### 2. Set environment variables

For local development, the application uses local MySQL and development-only placeholder values where noted. Set your database and mail environment variables before using OTP email:

| Variable | Description | Example |
|---|---|---|
| `DB_USERNAME` | MySQL username | `root` |
| `DB_PASSWORD` | MySQL password | `yourpassword` |
| `MAIL_USERNAME` | Gmail address used to send OTP emails | `you@gmail.com` |
| `MAIL_PASSWORD` | Gmail App Password (not your regular password) | `abcd efgh ijkl mnop` |
| `RAZORPAY_KEY_ID` | Razorpay test/live key ID | `rzp_test_xxxxxxxx` |
| `RAZORPAY_KEY_SECRET` | Razorpay test/live key secret | `xxxxxxxxxxxxxxxx` |
| `STRIPE_SECRET_KEY` | Stripe test/live secret key | `sk_test_xxxxxxxx` |
| `JWT_SECRET_BASE64` | Base64-encoded random key of at least 32 bytes | Generate with the command below |

**Windows (PowerShell), per session:**
```powershell
$env:DB_PASSWORD="yourpassword"
$env:MAIL_USERNAME="you@gmail.com"
$env:MAIL_PASSWORD="your-app-password"
$env:RAZORPAY_KEY_ID="rzp_test_xxxxxxxx"
$env:RAZORPAY_KEY_SECRET="your-razorpay-secret"
$env:JWT_SECRET_BASE64=[Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
```

**Or, in IntelliJ:** Run → Edit Configurations → your Spring Boot config → Environment variables → add each `KEY=value` pair.

### 3. Run the app

```bash
./mvnw spring-boot:run
```

(or `mvnw.cmd spring-boot:run` on Windows without a Unix-like shell)

The API starts on **http://localhost:5454**.

In local development, `spring.jpa.hibernate.ddl-auto=update` creates/updates tables on startup.

## Production deployment

The backend and React frontend are separate applications. Deploy the backend JAR to a Java 17 host and the frontend repository to a static/web host. Use a managed MySQL database with TLS enabled; configure the frontend to call the deployed backend URL. Do not expose MySQL to the public internet.

1. Build and verify the backend: `.\mvnw.cmd clean verify`. Deploy `target\ecommerce-multivendor-0.0.1-SNAPSHOT.jar` using `java -jar`; the hosting platform should set `SPRING_PROFILES_ACTIVE=prod` and provide its assigned `PORT`.
2. Set these environment variables in the backend host's secret/configuration manager. Never put production credentials in source files or commit them.

| Variable | Production value |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `DB_URL` | Managed MySQL JDBC URL with TLS required, e.g. `jdbc:mysql://DB_HOST:3306/multivendor_ecommerce?sslMode=REQUIRED&serverTimezone=UTC` |
| `DB_USERNAME`, `DB_PASSWORD` | Dedicated least-privilege application database account |
| `JWT_SECRET_BASE64` | Newly generated random Base64 key (at least 32 decoded bytes); keep stable between restarts and rotate deliberately |
| `FRONTEND_URL` | Exact public frontend origin, e.g. `https://shop.example.com` (no trailing slash) |
| `MAIL_USERNAME`, `MAIL_PASSWORD` | Production SMTP account and app/API password |
| `RAZORPAY_KEY_ID`, `RAZORPAY_KEY_SECRET` | Production keys only when live payments are enabled |
| `STRIPE_SECRET_KEY` | Production Stripe secret key |

`application-prod.properties` requires these values, disables SQL logging, and sets Hibernate to `validate` so startup will fail rather than silently alter the production schema. **Before first production startup, create and review a versioned database migration for the current entity schema and test it against a fresh database. This repository does not yet include a migration baseline/tool**, so production schema creation and future schema updates are not automated. Do not switch production to `ddl-auto=update` as a workaround. Keep separate development, staging, and production databases; schedule automated backups and periodically test restores.

After deployment, verify OTP emails, seller verification links, CORS from the real frontend origin, login/token handling, order creation, and test-mode payment success/cancel flows before enabling live payment keys. Payment webhooks, monitoring/alerts, and automated migration testing should be in place before accepting real orders.

## Project Structure

```
src/main/java/com/govind/ecommerce/
├── config/        # Security, JWT, app-level config
├── controller/     # REST endpoints
├── domain/         # Enums (roles, statuses)
├── exceptions/      # Custom exceptions & global handler
├── model/          # JPA entities
├── repository/      # Spring Data repositories
├── request/         # Request DTOs
├── response/        # Response DTOs
├── service/         # Service interfaces
├── service/impl/     # Service implementations
└── utils/          # Helpers (OTP generation, etc.)
```

## Key Features

- **Auth** — OTP-based signup/login via email, JWT session tokens, role-based access (`ROLE_CUSTOMER`, `ROLE_SELLER`, `ROLE_ADMIN`)
- **Catalog** — categorized products, seller-managed listings
- **Cart & Wishlist** — per-user, persisted server-side
- **Checkout & Payments** — Razorpay payment links, Stripe checkout sessions, order + transaction records created on successful payment
- **Seller Dashboard** — orders, products, transactions, seller reports
- **Admin** — seller approval, coupons, homepage content management

## Notes

- Production secrets are required through environment variables in the `prod` profile; never commit real credentials.
- Frontend (React) lives in a separate repository: [ecommerce-react](https://github.com/Manogna-Maggidi/ecommerce-react), expected to run on `http://localhost:3000` (CORS is configured for this origin).