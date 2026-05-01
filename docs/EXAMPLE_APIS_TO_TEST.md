# Example APIs to Test

Use **API Gateway** base URL: **http://localhost:8080**. Ensure API Gateway and the target service are running (see [RUN_FROM_IDE.md](RUN_FROM_IDE.md)).

---

## 1. No auth required

### Catalog — list categories
```bash
curl -s http://localhost:8080/catalog/categories
```

### Catalog — list services (optional: `?categoryId=<uuid>&page=0&size=20`)
```bash
curl -s http://localhost:8080/catalog/services
```

### Auth — signup
```bash
curl -s -X POST http://localhost:8080/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "email": "customer@example.com",
    "password": "SecurePass123!",
    "role": "CUSTOMER",
    "firstName": "John",
    "lastName": "Doe",
    "phone": "+919876543210"
  }'
```

### Auth — login (use this to get a token for protected APIs)
```bash
curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "customer@example.com", "password": "SecurePass123!"}'
```
Save `accessToken` from the response for the next steps.

---

## 2. With auth (use token from login)

Replace `YOUR_ACCESS_TOKEN` with the `accessToken` from login. Most services expect header: **`X-Auth-Id`** with the **user UUID** (same as `userId` from signup/login). The gateway or auth layer may set this from the JWT; if not, use the `userId` from signup response.

### User — get my profile
```bash
# Use the userId returned from signup/login as X-Auth-Id
curl -s http://localhost:8080/users/me \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -H "X-Auth-Id: USER_UUID_FROM_SIGNUP"
```

### User — update my profile
```bash
curl -s -X PUT http://localhost:8080/users/me \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -H "X-Auth-Id: USER_UUID_FROM_SIGNUP" \
  -d '{"firstName": "Jane", "lastName": "Doe", "phone": "+919876543211"}'
```

### Providers — list (optional query: `?service=electrician&pincode=110001`)
```bash
curl -s http://localhost:8080/providers
```

### Reviews — list by provider
```bash
# Replace PROVIDER_UUID with a real provider id
curl -s "http://localhost:8080/reviews?providerId=PROVIDER_UUID&page=0&size=20"
```

### Reviews — provider rating summary
```bash
curl -s http://localhost:8080/reviews/providers/PROVIDER_UUID/summary
```

---

## 3. Create booking (customer flow)

You need: a **serviceId** from `/catalog/services`, an **addressId** (create via `POST /users/me/addresses` first), and **X-Auth-Id** = customer user UUID.

### Add address (so you can use it in booking)
```bash
curl -s -X POST http://localhost:8080/users/me/addresses \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -H "X-Auth-Id: USER_UUID_FROM_SIGNUP" \
  -d '{
    "label": "Home",
    "line1": "123 Main St",
    "line2": "Apt 4",
    "city": "Mumbai",
    "state": "MH",
    "pincode": "400001"
  }'
```

### Create booking
```bash
# Use serviceId from GET /catalog/services, addressId from POST /users/me/addresses
curl -s -X POST http://localhost:8080/bookings \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -H "X-Auth-Id: USER_UUID_FROM_SIGNUP" \
  -d '{
    "serviceId": "SERVICE_UUID",
    "addressId": "ADDRESS_UUID",
    "scheduledAt": "2025-04-20T10:00:00Z",
    "notes": "Please call before arrival"
  }'
```

---

## 4. Payment & review (after booking)

### Initiate payment
```bash
curl -s -X POST http://localhost:8080/payments \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -H "X-Auth-Id: USER_UUID_FROM_SIGNUP" \
  -d '{"bookingId": "BOOKING_UUID", "amount": 350.00, "paymentMethod": "CARD"}'
```

### Submit review (e.g. after booking completed)
```bash
curl -s -X POST http://localhost:8080/reviews \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -H "X-Auth-Id: USER_UUID_FROM_SIGNUP" \
  -d '{"bookingId": "BOOKING_UUID", "rating": 5, "comment": "Very professional."}'
```

---

## Quick test order

1. **Catalog:** `curl -s http://localhost:8080/catalog/categories`
2. **Signup:** `POST /auth/signup` (body above)
3. **Login:** `POST /auth/login` (body above) → copy `accessToken` and `userId`
4. **Profile:** `GET /users/me` with `Authorization: Bearer <token>` and `X-Auth-Id: <userId>`
5. **Services:** `GET /catalog/services` → pick a `serviceId` for booking
6. **Address:** `POST /users/me/addresses` → use returned `id` as `addressId`
7. **Booking:** `POST /bookings` with `serviceId`, `addressId`, `scheduledAt`

**Postman:** Import collections from `docs/postman/` — see `docs/postman/README.md`. Main reference: `Platform Backend API.postman_collection.json`. Scenario runners: `Scenario-E2E-Marketplace.postman_collection.json`, `Scenario-Customer-Quick-Path.postman_collection.json`, `Scenario-Admin-Moderation.postman_collection.json`. Optional environment: `Local.postman_environment.json`.

Full API reference: [API.md](API.md).
