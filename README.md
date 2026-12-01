# Chaurasia Marriage Hall — Booking Backend

Spring Boot 3 / Java 17 / PostgreSQL booking API with a strict one-active-booking-per-date rule enforced at the database level.

---

## Prerequisites

- Java 17, Maven 3.9+
- PostgreSQL 14+ (local) **or** Google Cloud SQL (production)
- Docker (for container build / Cloud Run)
- `gcloud` CLI (for Cloud Run deploy)

---

## Local Development

### 1. Start PostgreSQL

```bash
docker run -d --name pg \
  -e POSTGRES_DB=booking \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 postgres:16
```

### 2. Run the app

```bash
export DB_HOST=localhost
export DB_NAME=booking
export DB_USER=postgres
export DB_PASSWORD=postgres

mvn spring-boot:run -Dspring-boot.run.profiles=local
```

Flyway will auto-create all tables and the partial unique index on first start.

### 3. Run tests (including concurrency test)

```bash
# Requires a running local PostgreSQL (see step 1)
export DB_HOST=localhost DB_NAME=booking DB_USER=postgres DB_PASSWORD=postgres
mvn test -Dspring.profiles.active=local
```

---

## API Reference

### Availability

```
GET /api/availability?month=2025-08
```
Response:
```json
{ "bookedDates": ["2025-08-15", "2025-08-22"] }
```

### Create Hold (48 h)

```
POST /api/bookings/hold
Content-Type: application/json

{
  "customerName": "Ramesh Chaurasia",
  "phone": "9876543210",
  "email": "ramesh@example.com",
  "address": "123 Main St, Varanasi",
  "eventDate": "2025-08-15",
  "eventType": "Wedding",
  "guestCount": 300,
  "totalAmount": 75000.00
}
```
- Creates customer if phone is new; reuses existing customer otherwise.
- Returns `201 Created` with booking JSON.
- Returns `409 Conflict` with `{"error":"Ye date already booked hai."}` if date is taken.

### Confirm Booking

```
POST /api/bookings/{id}/confirm
```

### Cancel Booking

```
POST /api/bookings/{id}/cancel
```

### Admin List

```
GET /api/bookings?status=HOLD&month=2025-08
```
Both query params are optional.

### Add Payment

```
POST /api/bookings/{id}/payments
Content-Type: application/json

{
  "amount": 25000.00,
  "mode": "UPI",
  "receiptUrl": "https://storage.example.com/receipts/abc.pdf"
}
```
`mode` must be one of `CASH`, `UPI`, `BANK`.

### Expire Holds (manual trigger)

```
POST /internal/expire-holds
```
Also runs automatically every 15 minutes via `@Scheduled`.

---

## Docker Build & Run

```bash
docker build -t chaurasia-booking .

docker run -p 8080:8080 \
  -e DB_NAME=booking \
  -e DB_USER=postgres \
  -e DB_PASSWORD=postgres \
  -e CLOUD_SQL_INSTANCE=my-project:asia-south1:my-instance \
  chaurasia-booking
```

---

## Deploy to Google Cloud Run

### 1. Create Cloud SQL (PostgreSQL) instance

```bash
gcloud sql instances create chaurasia-db \
  --database-version=POSTGRES_16 \
  --tier=db-f1-micro \
  --region=asia-south1

gcloud sql databases create booking --instance=chaurasia-db
gcloud sql users set-password postgres --instance=chaurasia-db --password=<DB_PASSWORD>
```

### 2. Build and push container

```bash
PROJECT_ID=$(gcloud config get-value project)

gcloud builds submit --tag gcr.io/$PROJECT_ID/chaurasia-booking
```

### 3. Deploy to Cloud Run

```bash
gcloud run deploy chaurasia-booking \
  --image gcr.io/$PROJECT_ID/chaurasia-booking \
  --platform managed \
  --region asia-south1 \
  --allow-unauthenticated \
  --add-cloudsql-instances $PROJECT_ID:asia-south1:chaurasia-db \
  --set-env-vars \
    CLOUD_SQL_INSTANCE=$PROJECT_ID:asia-south1:chaurasia-db,\
    DB_NAME=booking,\
    DB_USER=postgres,\
    DB_PASSWORD=<DB_PASSWORD>
```

Cloud Run automatically injects the `PORT` environment variable; the app reads it via `server.port=${PORT:8080}`.

---

## Business Rule — One Active Booking Per Date

Enforced at two layers:

1. **Service layer** — pre-check before insert for a clean `409` response.
2. **Database layer** — partial unique index is the true concurrency guard:

```sql
CREATE UNIQUE INDEX one_booking_per_day ON bookings(event_date)
    WHERE status IN ('HOLD','CONFIRMED');
```

Any race condition that bypasses the service check will be caught by PostgreSQL and translated to `409` by the `DataIntegrityViolationException` handler in `GlobalExceptionHandler`.

---

## Project Structure

```
src/main/java/com/chaurasia/booking/
├── BookingApplication.java
├── controller/
│   ├── AvailabilityController.java
│   ├── BookingController.java
│   └── InternalController.java
├── dto/
│   ├── HoldRequest.java
│   ├── PaymentRequest.java
│   └── BookingResponse.java
├── entity/
│   ├── Customer.java
│   ├── Booking.java
│   └── Payment.java
├── exception/
│   ├── DateAlreadyBookedException.java
│   └── GlobalExceptionHandler.java
├── repository/
│   ├── CustomerRepository.java
│   ├── BookingRepository.java
│   └── PaymentRepository.java
└── service/
    ├── BookingService.java
    └── HoldExpiryService.java
src/main/resources/
├── application.properties          # Cloud SQL / production
├── application-local.properties    # plain JDBC for local dev
└── db/migration/V1__init.sql
src/test/java/com/chaurasia/booking/
└── ConcurrencyTest.java
Dockerfile
pom.xml
README.md
```
