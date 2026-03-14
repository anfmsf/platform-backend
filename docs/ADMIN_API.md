# Admin Panel API

All admin endpoints require a valid JWT with **role = ADMIN**. Call them through the API Gateway with header: `Authorization: Bearer <access_token>`.

**Base URL:** `http://localhost:8080` (gateway). Admin paths are under `/admin/<service>/...` and are rewritten to `<service>/admin/...` on the backend.

---

## 1. Auth (user management)

| Method | Gateway path | Description |
|--------|----------------|-------------|
| GET | /admin/auth/users | List all users (paginated) |
| PATCH | /admin/auth/users/{id}/enabled | Enable or disable a user |

**GET /admin/auth/users?page=0&size=20**
```json
// Response 200
{
  "content": [
    {
      "id": "uuid",
      "email": "user@example.com",
      "role": "CUSTOMER",
      "enabled": true,
      "createdAt": "2025-03-14T12:00:00Z"
    }
  ],
  "totalElements": 50,
  "totalPages": 3,
  "size": 20,
  "number": 0
}
```

**PATCH /admin/auth/users/{id}/enabled**
```json
// Request body
{ "enabled": false }

// Response 200 — same shape as one user in list
```

---

## 2. Providers

| Method | Gateway path | Description |
|--------|----------------|-------------|
| GET | /admin/providers | List all providers (any status), paginated |
| PATCH | /admin/providers/{id}/status | Set provider status (ACTIVE, SUSPENDED, PENDING_VERIFICATION) |

**GET /admin/providers?page=0&size=20**
```json
// Response 200 — same PageResponse as public GET /providers, but each item includes "status"
{
  "content": [
    {
      "id": "uuid",
      "businessName": "QuickFix",
      "firstName": "Ramesh",
      "lastName": "Kumar",
      "serviceCategoryIds": ["uuid"],
      "pincodes": ["110001"],
      "status": "PENDING_VERIFICATION"
    }
  ],
  "totalElements": 10,
  "totalPages": 1,
  "size": 20,
  "number": 0
}
```

**PATCH /admin/providers/{id}/status**
```json
// Request body
{ "status": "ACTIVE" }

// Response 200 — full provider DTO
```

---

## 3. Bookings

| Method | Gateway path | Description |
|--------|----------------|-------------|
| GET | /admin/bookings | List all bookings (paginated) |

**GET /admin/bookings?page=0&size=20**
```json
// Response 200
{
  "content": [
    {
      "id": "uuid",
      "customerId": "uuid",
      "providerId": "uuid",
      "serviceId": "uuid",
      "addressId": "uuid",
      "status": "CONFIRMED",
      "scheduledAt": "2025-03-20T10:00:00Z",
      "totalAmount": 350.00,
      "currency": "INR",
      "createdAt": "2025-03-14T12:00:00Z"
    }
  ],
  "totalElements": 100,
  "totalPages": 5,
  "size": 20,
  "number": 0
}
```

---

## Security

- **Gateway:** Validates JWT for every request. For paths starting with `/admin/`, returns **403** if the token is missing or role is not ADMIN. On valid token, adds headers **X-Auth-Id** and **X-Auth-Role** to the request to downstream services.
- **Services:** Auth, Provider, and Booking services each have an admin path prefix (`/auth/admin/`, `/providers/admin/`, `/bookings/admin/`). They trust X-Auth-Id and X-Auth-Role (set by the gateway) and require **ROLE_ADMIN** for those paths.

To obtain an admin token, sign up or create a user with `role: "ADMIN"` (e.g. via auth signup or a DB seed) and then call `POST /auth/login` with that user’s credentials.
