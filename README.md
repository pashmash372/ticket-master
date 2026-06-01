# Ticketmaster Capstone — Event Ticketing Backend

A microservice-based event ticketing platform inspired by Ticketmaster, implementing the full booking lifecycle: user authentication, organiser event setup, seat inventory, lock-before-pay checkout, payment processing, booking confirmation, and ticket issuance.

Built as a Master of Science in Computer Science capstone project for Scaler Neovarsity – Woolf.

## Architecture

Five Spring Boot microservices + a Razorpay stub:

| Service | Port | Database | Responsibility |
|---|---|---|---|
| user-service | 8080 | auth_db | Registration, login, JWT, refresh tokens, admin user mgmt |
| event-management-service | 8081 | event_db | Venues, sections, seats, events, pricing, publish |
| booking-service | 8082 | booking_db | Checkout orchestration, bookings, items, tickets |
| seats-allocation-service | 8083 | allocation_db | Runtime seat state, lock/confirm/release |
| payment-service | 8084 | payment_db | Payment lifecycle, webhook verification |
| razorpay-stub | 8099 | (none) | Local payment provider simulation |

**Infrastructure**: PostgreSQL 16, Apache Kafka, Zookeeper — all via Docker Compose.

## Tech Stack

- Java 21, Spring Boot 3.3, Spring Web, Spring Data JPA, Spring Security
- PostgreSQL 16 with Flyway migrations
- Apache Kafka for async event inventory propagation
- JWT (HS256) for user auth, HMAC-SHA256 for webhook signatures, BCrypt for passwords
- Maven multi-module
- JUnit 5, Mockito, Spring Boot Test

## Project Structure

![img.png](img.png)

## Quick Start

### Prerequisites

- Java 21
- Maven 3.9+
- Docker & Docker Compose
- `jq` (for E2E script): `brew install jq` or `apt install jq`

### Bring up infra

```bash
docker compose up -d postgres kafka zookeeper
docker exec -it tm-postgres psql -U tm_admin -l   # verify 5 service DBs created
```

### Build everything

```bash
mvn clean install -DskipTests
```

### Run services (one per terminal, in this order)

```bash
mvn -pl user-service              spring-boot:run    # :8080
mvn -pl event-management-service  spring-boot:run    # :8081
mvn -pl seats-allocation-service  spring-boot:run    # :8083
mvn -pl payment-service           spring-boot:run    # :8084
mvn -pl booking-service           spring-boot:run    # :8082
mvn -pl razorpay-stub             spring-boot:run    # :8099
```

### Run the end-to-end validation

```bash
./e2e/run-e2e.sh
```

Expected output:

![img_1.png](img_1.png)

## Default Credentials

The user-service Flyway migration seeds a platform admin:

- Email: `admin@ticketmaster.local`
- Password: `Admin@12345`

## Core API Summary

### user-service (8080)
| Method | Path | Description |
|---|---|---|
| POST | `/auth/register` | Register customer |
| POST | `/auth/login` | Login, receive access + refresh tokens |
| POST | `/auth/refresh` | Refresh tokens (rotated) |
| POST | `/auth/logout` | Revoke all refresh tokens |
| GET | `/users/me` | Authenticated profile |
| GET | `/admin/users` | List users (admin) |
| PATCH | `/admin/users/{id}/role` | Update role/status (admin) |

### event-management-service (8081)
| Method | Path | Description |
|---|---|---|
| POST | `/venues` | Create venue (organiser) |
| POST | `/venues/{id}/sections` | Create section |
| POST | `/venues/{id}/sections/{sid}/seats/generate` | Bulk-generate seats |
| POST | `/organiser/events` | Create event (DRAFT) |
| POST | `/organiser/events/{id}/pricing` | Set section pricing |
| POST | `/organiser/events/{id}/inventory/init` | Create event_seats snapshot |
| POST | `/organiser/events/{id}/publish` | Publish + fire Kafka message |
| GET | `/public/events` | Browse published events |
| GET | `/public/events/{id}` | Event details |

### seats-allocation-service (8083)
| Method | Path | Description |
|---|---|---|
| GET | `/events/{id}/seats` | Customer-facing seat availability |
| POST | `/internal/seats/{eventId}/locks` | Lock seats (internal) |
| POST | `/internal/seats/confirm` | Confirm locked seats → BOOKED |
| POST | `/internal/seats/release` | Release a lock |
| GET | `/internal/seats/by-booking/{id}` | List seats for a booking |

### booking-service (8082)
| Method | Path | Description |
|---|---|---|
| POST | `/bookings/checkout` | Lock + initiate payment |
| GET | `/bookings` | List user bookings |
| GET | `/bookings/{id}` | Booking detail |
| GET | `/bookings/{id}/tickets` | Tickets for a booking |
| GET | `/tickets/scan/{ticketCode}` | Gate scan (open) |
| POST | `/internal/v1/bookings/payment-callback` | Webhook from payment-service |

### payment-service (8084)
| Method | Path | Description |
|---|---|---|
| POST | `/internal/v1/payments/initiate` | Create provider order |
| POST | `/internal/v1/payments/webhook` | Receive HMAC-signed callback |

## Key Design Decisions

1. **Lock-before-pay**: seats are LOCKED in seats-allocation before payment is initiated. If payment fails, the lock is released.
2. **Idempotency** at every mutating boundary:
    - `payment_idempotency` (user_id, key)
    - `allocation_idempotency` (key, operation)
    - `processed_webhooks` (provider, provider_event_id)
    - `booking_fulfillment_requests` (payment_id) for retry-safe finalization
3. **Cross-service references via UUIDs only** — no FK across service boundaries (database per service).
4. **Pessimistic row locking** (`SELECT ... FOR UPDATE`) on `event_seats` during lock operation prevents double-booking under concurrent checkouts.
5. **Lazy lock expiry** — no scheduled job; expired locks are auto-reclaimed on next read.
6. **HMAC-SHA256 webhook verification** with constant-time comparison.
7. **Service-to-service auth** via shared `X-Internal-Token` header on `/internal/*` routes.

## Database Schemas

Per the PDF specification, each service owns its own schema with no cross-schema FKs.

- `auth_db` — users, refresh_tokens
- `event_db` — venues, venue_sections, venue_seats, events, event_section_pricing, event_seats
- `allocation_db` — event_inventory_context, event_seats, allocation_idempotency
- `booking_db` — bookings, booking_items, tickets, booking_fulfillment_requests
- `payment_db` — payments, payment_idempotency, processed_webhooks

## Testing

```bash
mvn test                                 # all unit/integration tests
./e2e/run-e2e.sh                         # full end-to-end validation
```

## Production Considerations (out of scope)

The current implementation is validated locally. For production:

- **Deploy**: ECS Fargate behind ALB; RDS PostgreSQL Multi-AZ; MSK for Kafka; ElastiCache Redis for cache; Secrets Manager for credentials
- **Add**: API gateway, centralized logging, distributed tracing, CI/CD pipeline
- **Harden**: load tests for peak ticket sales, chaos testing, real Razorpay integration with reconciliation, refund flows, gate-agent JWT for ticket scanning

## License

MIT — capstone academic project.