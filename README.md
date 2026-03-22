# Cobra Server

Spring Boot 3 + PostgreSQL backend for the Cobra multi-platform IPTV application.

## Tech Stack

- Java 21
- Spring Boot 3.3
- Spring Security 6 (JWT, stateless)
- Spring Data JPA + Hibernate
- PostgreSQL
- Liquibase (database migrations)
- Maven
- Lombok

## Prerequisites

- JDK 21+
- Maven 3.9+
- PostgreSQL 14+

## Setup

### 1. Create the database

```sql
CREATE DATABASE cobra_db;
```

### 2. Configure application.properties

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/cobra_db
spring.datasource.username=your_username
spring.datasource.password=your_password

# Generate a base64-encoded secret (min 32 bytes / 256 bits):
# openssl rand -base64 32
cobra.jwt.secret=your_base64_encoded_secret_here

# Must be exactly 16, 24, or 32 characters (AES-128/192/256):
cobra.aes.secret-key=your_32_char_secret_key_here____
```

### 3. Build and run

```bash
mvn clean package -DskipTests
java -jar target/cobra-server-0.0.1-SNAPSHOT.jar
```

Or run directly with Maven:

```bash
mvn spring-boot:run
```

The server starts on `http://localhost:8080`.

Liquibase will automatically run all migrations on startup and create the full schema.

## Configuration Reference

| Property | Default | Description |
|---|---|---|
| `server.port` | `8080` | HTTP port |
| `spring.datasource.url` | — | PostgreSQL JDBC URL |
| `spring.datasource.username` | — | DB username |
| `spring.datasource.password` | — | DB password |
| `cobra.jwt.secret` | — | Base64 JWT signing key (min 32 bytes) |
| `cobra.jwt.access-token-expiration-ms` | `900000` | Access token TTL (15 min) |
| `cobra.jwt.refresh-token-expiration-ms` | `2592000000` | Refresh token TTL (30 days) |
| `cobra.aes.secret-key` | — | AES encryption key (16/24/32 chars) |
| `cobra.device.trial-duration-days` | `7` | Trial period for new devices |
| `cobra.cors.allowed-origins` | `*` | Comma-separated allowed origins |

## API Overview

### Public endpoints (no auth required)

| Method | Path | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Login → access + refresh tokens |
| POST | `/api/auth/refresh-token` | Rotate refresh token |
| POST | `/api/auth/logout` | Revoke refresh token |
| POST | `/api/auth/forgot-password` | Request password reset (stub) |
| POST | `/api/auth/reset-password` | Reset password (stub) |
| POST | `/api/device/check` | Check/auto-register device |
| POST | `/api/device/register` | Explicit device registration |

### Authenticated endpoints (Bearer JWT)

| Method | Path | Description |
|---|---|---|
| GET | `/api/user/profile` | Get current user profile |
| PUT | `/api/user/profile` | Update profile |
| GET | `/api/user/preferences` | Get user preferences |
| PUT | `/api/user/preferences` | Update preferences |
| GET | `/api/sources` | List sources (global + device + user) |
| POST | `/api/sources` | Create user-scoped source |
| PUT | `/api/sources/:id` | Update source (owner/admin) |
| DELETE | `/api/sources/:id` | Delete source (owner/admin) |
| GET | `/api/favorites` | List favorites |
| POST | `/api/favorites` | Add favorite |
| DELETE | `/api/favorites/:contentId` | Remove favorite |
| GET | `/api/history` | Watch history (paginated) |
| POST | `/api/history` | Upsert watch progress |
| DELETE | `/api/history/:contentId` | Remove history entry |
| DELETE | `/api/history` | Clear all history |

### Admin endpoints (Bearer JWT + is_admin=true)

| Method | Path | Description |
|---|---|---|
| GET | `/api/admin/devices` | List devices (filterable by status) |
| GET | `/api/admin/devices/:id` | Get device |
| PUT | `/api/admin/devices/:id` | Update device |
| POST | `/api/admin/devices/:id/authorize` | Authorize device |
| POST | `/api/admin/devices/:id/revoke` | Revoke device |
| GET | `/api/admin/users` | List users |
| GET | `/api/admin/users/:id` | Get user |
| POST | `/api/admin/users` | Create user |
| PUT | `/api/admin/users/:id` | Update user |
| DELETE | `/api/admin/users/:id` | Delete user |
| GET | `/api/admin/sources` | List all sources |
| POST | `/api/admin/sources` | Create admin source |
| PUT | `/api/admin/sources/:id` | Update source |
| DELETE | `/api/admin/sources/:id` | Delete source |
| POST | `/api/admin/sources/:id/assign` | Assign source to devices |
| POST | `/api/admin/sources/:id/global` | Push source to all devices |

## Authentication Flow

1. **Register** → `POST /api/auth/register`
2. **Login** → `POST /api/auth/login` → receive `access_token` (15 min) + `refresh_token` (30 days)
3. **Use API** → `Authorization: Bearer <access_token>`
4. **Refresh** → `POST /api/auth/refresh-token` with `{ "refreshToken": "..." }` → new token pair
5. **Logout** → `POST /api/auth/logout` with `{ "refreshToken": "..." }`

## Device Flow

Send `X-Device-Key` header with all authenticated requests to enable device-specific source filtering.

Device check on app launch:
```json
POST /api/device/check
{
  "device_key": "android-id-or-vendor-id",
  "mac_address": "AA:BB:CC:DD:EE:FF",
  "os_name": "Android",
  "os_version": "14",
  "device_model": "Pixel 8",
  "app_version": "1.0.0",
  "is_physical_device": true
}
```

Response:
```json
{
  "authorized": true,
  "is_trial": true,
  "expires_at": "2026-03-26T00:00:00Z",
  "message": "Trial access granted for 7 days"
}
```

## Error Response Format

```json
{
  "error": "ERROR_CODE",
  "message": "Human readable description",
  "timestamp": "2026-03-19T12:00:00Z"
}
```

Error codes: `UNAUTHORIZED`, `FORBIDDEN`, `NOT_FOUND`, `VALIDATION_ERROR`, `DUPLICATE_ENTRY`, `DEVICE_NOT_AUTHORIZED`, `DEVICE_EXPIRED`, `INTERNAL_ERROR`

## Security Notes

- Refresh tokens are stored as SHA-256 hashes — raw token is never persisted
- Xtream source passwords are AES-256-GCM encrypted at rest
- JWT access tokens contain `userId`, `username`, `isAdmin` claims
- All admin endpoints require `ROLE_ADMIN` (checked from JWT claims)
