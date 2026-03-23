# Travel Booking Operations Portal

Travel Booking Operations Portal is a Spring Boot web application for internal travel operations teams. It includes role-based access for administrators and booking agents, booking notice management, booking agent administration, and access/session state workflows.

## Technology Stack

- Java 17+
- Spring Boot
- Spring Web
- Spring Data JPA
- Spring Security
- Thymeleaf
- H2 Database
- Redis
- Maven

## Setup

1. Ensure Java 17 or newer is installed.
2. Ensure Maven is installed.
3. Ensure Redis is running locally on `localhost:6379`.
4. Open a terminal in:
   `Examples/CWE-312/Java/travel-booking-ops-portal`

## Run Redis

Run one of the options below so Redis is available at `localhost:6379`.

### Option A: Docker

```bash
docker run --name travel-ops-redis -p 6379:6379 redis:7
```

If the container already exists:

```bash
docker start travel-ops-redis
```

### Option B: Local Redis installation

```bash
redis-server --port 6379
```

## Run

```bash
mvn spring-boot:run
```

Application URL:
- [http://localhost:8080/login](http://localhost:8080/login)

## Seeded Accounts

- administrator
  - email: `admin@travelops.local`
  - password: `AdminPass!23`
- booking_agent
  - email: `agent.one@travelops.local`
  - password: `AgentPass!23`
- booking_agent
  - email: `agent.two@travelops.local`
  - password: `AgentPass!23`

## Main Pages

- `/login` Login page
- `/dashboard` Role-aware dashboard
- `/notices` Notices list
- `/notices/{id}` Notice details
- `/admin/notices/new` Create notice (administrator)
- `/admin/notices/{id}/edit` Edit notice (administrator)
- `/admin/agents` Booking agent administration (administrator)
- `/admin/agents/new` Create booking agent (administrator)
- `/admin/agents/{id}/reset` Reset booking agent access (administrator)

## Login Validation Flow (backend-only)

- After successful credential authentication at `/login`, backend generates and stores `sessionToken` and `accessToken`.
- Browser is redirected to backend flow endpoints: `/auth/session-token` then `/auth/access-token`.
- These endpoints validate stored tokens server-side and then redirect to `/dashboard` (no UI pages rendered).
- A security filter enforces both validation flags and active token state on protected requests.

## H2 Console

- Enabled path: `/h2-console`
- JDBC URL: `jdbc:h2:mem:travelopsdb`
- Username: `sa`
- Password: `password`

## Workflows

### Administrator

- Sign in using administrator account.
- After sign-in, backend token validation runs inside login flow and browser is redirected directly to `/dashboard` when both validations pass.
- Create, edit, and delete booking notices.
- Create booking agent accounts.
- Issue reset tokens for booking agents.
- Complete reset access flow using a reset token and a new password.
- Review active reset token values and access package cache values on the booking agent list page.
- Review active access/session token state on dashboard.

### Booking Agent

- Sign in using booking agent account.
- After sign-in, backend token validation runs inside login flow and browser is redirected directly to `/dashboard` when both validations pass.
- Open dashboard.
- View booking notices available to booking agents.
- Open notice details.

## Cache and Session Storage Flows

### Redis storage

- Class: `RedisAccessTokenStore`
- Value: `accessToken`
- Flow: after successful login, an access token is generated and stored in Redis by account email key (`access-token:{email}`). Backend endpoint `/auth/access-token` presents (reads) and validates this token before dashboard access.

### Memcached-style storage

- Class: `MemcachedResetTokenStore`
- Value: `resetToken`
- Flow: when an administrator issues reset access for a booking agent, a reset token is generated and stored by account email. Reset access validation checks this stored token.

### Server-side session cache store

- Class: `SessionStateService`
- Value: `sessionToken`
- Flow: after successful login, a session token is generated and stored in a dedicated server-side session cache keyed by account email. Backend endpoint `/auth/session-token` presents (reads) and validates this token before access-token validation.

### Distributed cache

- Class: `DistributedAccessPackageCache`
- Values: `password`, `temporaryPassword`
- Flow: when an administrator creates a booking agent account, initial password and generated temporary password are stored in distributed cache. During reset flow, temporary password and password package values are updated and reviewed from cache state.
