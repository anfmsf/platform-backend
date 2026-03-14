# REST API Reference

Base URL via API Gateway: `http://localhost:8080` (or your gateway host). All protected endpoints require header: `Authorization: Bearer <access_token>`.

**Admin endpoints** (user management, provider status, list all bookings) are under `/admin/...` and require role **ADMIN**. See [ADMIN_API.md](ADMIN_API.md).

---

## Auth Service (prefix: `/auth`)

| Method | Path | Description | Auth |
|--------|------|-------------|------|
| POST | /auth/signup | Register (customer or provider) | No |
| POST | /auth/login | Login, returns access + refresh token | No |
| POST | /auth/refresh | Refresh access token | No (body: refresh_token) |
| POST | /auth/logout | Invalidate refresh token | Yes |
| GET | /auth/me | Current user info (sub, role) | Yes |

### Request/Response Examples

**POST /auth/signup**
```json
// Request
{
  "email": "customer@example.com",
  "password": "SecurePass123!",
  "role": "CUSTOMER",
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+919876543210"
}

// Response 201
{
  "userId": "uuid",
  "email": "customer@example.com",
  "role": "CUSTOMER",
  "message": "Registration successful"
}
```

**POST /auth/login**
```json
// Request
{ "email": "customer@example.com", "password": "SecurePass123!" }

// Response 200
{
  "accessToken": "eyJhbGc...",
  "refreshToken": "eyJhbGc...",
  "expiresIn": 3600,
  "tokenType": "Bearer"
}
```

---

## User Service (prefix: `/users`)

| Method | Path | Description | Auth |
|--------|------|-------------|------|
| GET | /users/me | Current customer profile | CUSTOMER |
| PUT | /users/me | Update profile | CUSTOMER |
| GET | /users/me/addresses | List addresses | CUSTOMER |
| POST | /users/me/addresses | Add address | CUSTOMER |
| GET | /users/me/addresses/{id} | Get address | CUSTOMER |
| PUT | /users/me/addresses/{id} | Update address | CUSTOMER |
| DELETE | /users/me/addresses/{id} | Delete address | CUSTOMER |
| GET | /users/{id} | Get user by id (internal/Feign) | Service |

---

## Provider Service (prefix: `/providers`)

| Method | Path | Description | Auth |
|--------|------|-------------|------|
| GET | /providers | List providers (filter: categoryId, pincode; only ACTIVE) | No |
| GET | /providers/{id} | Provider details | No |
| GET | /providers/me | Current provider profile | PROVIDER (X-Auth-Id) |
| PUT | /providers/me | Update provider profile | PROVIDER |
| GET | /providers/me/availability | My availability slots | PROVIDER |
| PUT | /providers/me/availability | Set availability | PROVIDER |
| GET | /providers/me/service-areas | My service areas | PROVIDER |
| PUT | /providers/me/service-areas | Set service areas | PROVIDER |
| GET | /providers/me/categories | My category IDs (catalog categories I offer) | PROVIDER |
| PUT | /providers/me/categories | Set my category IDs | PROVIDER |

**GET /providers?categoryId=uuid&pincode=110001&page=0&size=20**
```json
// Response 200
{
  "content": [
    {
      "id": "uuid",
      "businessName": "QuickFix Electric",
      "firstName": "Ramesh",
      "lastName": "Kumar",
      "serviceCategoryIds": ["uuid-of-electrician-category"],
      "pincodes": ["110001", "110002"]
    }
  ],
  "totalElements": 10,
  "totalPages": 1,
  "size": 20,
  "number": 0
}
```

**PUT /providers/me** — body: `{ "businessName", "firstName", "lastName", "phone", "email" }` (all optional)

**PUT /providers/me/availability** — body: array of `{ "dayOfWeek": 1-7 (Mon-Sun), "startTime": "09:00", "endTime": "18:00" }`. Replaces all slots.

**PUT /providers/me/service-areas** — body: array of `{ "pincode": "110001", "city": "New Delhi" }`. Replaces all areas.

**PUT /providers/me/categories** — body: array of category UUIDs from catalog. Replaces all.
```

---

## Catalog Service (prefix: `/catalog`)

| Method | Path | Description | Auth |
|--------|------|-------------|------|
| GET | /catalog/categories | List categories | No |
| GET | /catalog/categories/{id} | Category by id | No |
| GET | /catalog/services | List services (optional categoryId) | No |
| GET | /catalog/services/{id} | Service by id (price, duration) | No |

**GET /catalog/services?categoryId=uuid**
```json
// Response 200
{
  "content": [
    {
      "id": "uuid",
      "categoryCode": "ELECTRICIAN",
      "name": "Fan repair",
      "description": "Ceiling fan repair and installation",
      "basePrice": 350.00,
      "currency": "INR",
      "estimatedMins": 60
    }
  ]
}
```

---

## Booking Service (prefix: `/bookings`)

| Method | Path | Description | Auth |
|--------|------|-------------|------|
| POST | /bookings | Create booking | CUSTOMER |
| GET | /bookings/{id} | Get booking | Owner/Provider/Admin |
| GET | /bookings | My bookings (customer or provider) | Yes |
| PATCH | /bookings/{id}/cancel | Cancel booking | CUSTOMER/Provider |
| PATCH | /bookings/{id}/reschedule | Reschedule | CUSTOMER/Provider |
| PATCH | /bookings/{id}/status | Update status (e.g. IN_PROGRESS) | PROVIDER/Admin |

**POST /bookings**
```json
// Request
{
  "serviceId": "uuid",
  "addressId": "uuid",
  "scheduledAt": "2025-03-20T10:00:00Z",
  "notes": "Please call before arrival"
}

// Response 201
{
  "id": "uuid",
  "status": "REQUESTED",
  "scheduledAt": "2025-03-20T10:00:00Z",
  "totalAmount": 350.00,
  "currency": "INR"
}
```

**Booking statuses:** REQUESTED, CONFIRMED, IN_PROGRESS, COMPLETED, CANCELLED

---

## Payment Service (prefix: `/payments`)

| Method | Path | Description | Auth |
|--------|------|-------------|------|
| POST | /payments | Initiate payment for booking | CUSTOMER |
| GET | /payments/{id} | Get transaction | Owner |
| GET | /payments?bookingId= | List by booking | Owner |
| POST | /payments/{id}/refund | Request refund | Admin/CUSTOMER (policy) |

**POST /payments**
```json
// Request
{ "bookingId": "uuid", "amount": 350.00, "paymentMethod": "CARD" }

// Response 201
{
  "id": "uuid",
  "bookingId": "uuid",
  "status": "PENDING",
  "amount": 350.00,
  "gatewayRef": "txn_xxx"
}
```

---

## Review Service (prefix: `/reviews`)

| Method | Path | Description | Auth |
|--------|------|-------------|------|
| POST | /reviews | Submit review (after booking completed) | CUSTOMER |
| GET | /reviews?providerId= | List reviews for provider | No |
| GET | /reviews/{id} | Get review | No |
| GET | /reviews/providers/{id}/summary | Provider rating summary | No |

**POST /reviews**
```json
// Request
{ "bookingId": "uuid", "rating": 5, "comment": "Very professional." }

// Response 201
{ "id": "uuid", "rating": 5, "comment": "Very professional.", "createdAt": "..." }
```

---

## Notification Service

Primarily event-driven (Kafka). Optional REST for:

| Method | Path | Description | Auth |
|--------|------|-------------|------|
| GET | /notifications/me | My notification log (optional) | Yes |
| POST | /notifications/preferences | Update preferences | Yes |

---

## Pagination

List endpoints use Spring Data style:

- `?page=0&size=20&sort=createdAt,desc`

Response wrapper:

```json
{ "content": [...], "totalElements": 100, "totalPages": 5, "size": 20, "number": 0 }
```

---

## Error Response Format

```json
{
  "timestamp": "2025-03-14T12:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/bookings",
  "details": [ "scheduledAt must be in the future" ]
}
```
