# Database Design — Service Marketplace Platform

Each microservice owns **one PostgreSQL schema** (or database). No cross-database FK; integration via APIs and events.

---

## 1. Auth Service — Schema: `auth`

| Table | Purpose |
|-------|--------|
| users | Identity: email, password hash, role, linked to user_id in User Service |
| refresh_tokens | Refresh token value, user_id, expiry, revoked |
| roles | Role definitions (CUSTOMER, PROVIDER, ADMIN) |

### Tables

```sql
-- auth.users (identity only; profile in user-service)
CREATE TABLE auth.users (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email           VARCHAR(255) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    role            VARCHAR(50) NOT NULL,
    user_service_id UUID,  -- reference to user-service profile (logical only)
    enabled         BOOLEAN DEFAULT true,
    created_at      TIMESTAMPTZ DEFAULT now(),
    updated_at      TIMESTAMPTZ DEFAULT now()
);
CREATE INDEX idx_auth_users_email ON auth.users(email);
CREATE INDEX idx_auth_users_role ON auth.users(role);

CREATE TABLE auth.refresh_tokens (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id    UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    token      VARCHAR(512) NOT NULL UNIQUE,
    expires_at TIMESTAMPTZ NOT NULL,
    revoked    BOOLEAN DEFAULT false,
    created_at TIMESTAMPTZ DEFAULT now()
);
CREATE INDEX idx_refresh_tokens_user_id ON auth.refresh_tokens(user_id);
CREATE INDEX idx_refresh_tokens_token ON auth.refresh_tokens(token);
```

---

## 2. User Service — Schema: `user_service`

| Table | Purpose |
|-------|--------|
| customers | Customer profile (name, phone, linked auth id) |
| addresses | Customer addresses (type, line1, city, pincode, etc.) |
| booking_history | Denormalized view or snapshot of booking ids for history (optional; can be derived from Booking Service) |

```sql
CREATE TABLE user_service.customers (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    auth_id      UUID NOT NULL UNIQUE,
    first_name   VARCHAR(100) NOT NULL,
    last_name    VARCHAR(100),
    phone        VARCHAR(20) NOT NULL,
    created_at   TIMESTAMPTZ DEFAULT now(),
    updated_at   TIMESTAMPTZ DEFAULT now()
);
CREATE INDEX idx_customers_auth_id ON user_service.customers(auth_id);

CREATE TABLE user_service.addresses (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    customer_id UUID NOT NULL REFERENCES user_service.customers(id) ON DELETE CASCADE,
    type        VARCHAR(20) NOT NULL,  -- HOME, WORK, OTHER
    line1       VARCHAR(255) NOT NULL,
    line2       VARCHAR(255),
    city        VARCHAR(100) NOT NULL,
    state       VARCHAR(100),
    pincode     VARCHAR(20) NOT NULL,
    is_default  BOOLEAN DEFAULT false,
    created_at  TIMESTAMPTZ DEFAULT now(),
    updated_at  TIMESTAMPTZ DEFAULT now()
);
CREATE INDEX idx_addresses_customer_id ON user_service.addresses(customer_id);
```

---

## 3. Provider Service — Schema: `provider_service`

| Table | Purpose |
|-------|--------|
| providers | Provider profile, auth id, business name, service area |
| provider_services | Which catalog categories a provider offers (e.g. electrician, plumbing) |
| availability_slots | Availability windows (day of week, time range) |
| service_areas | Pincodes/cities served |

```sql
CREATE TABLE provider_service.providers (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    auth_id       UUID NOT NULL UNIQUE,
    business_name VARCHAR(255),
    first_name    VARCHAR(100) NOT NULL,
    last_name     VARCHAR(100),
    phone         VARCHAR(20) NOT NULL,
    email         VARCHAR(255),
    status        VARCHAR(30) DEFAULT 'PENDING_VERIFICATION',  -- PENDING_VERIFICATION, ACTIVE, SUSPENDED
    created_at    TIMESTAMPTZ DEFAULT now(),
    updated_at    TIMESTAMPTZ DEFAULT now()
);
CREATE INDEX idx_providers_auth_id ON provider_service.providers(auth_id);
CREATE INDEX idx_providers_status ON provider_service.providers(status);

CREATE TABLE provider_service.provider_services (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    provider_id UUID NOT NULL REFERENCES provider_service.providers(id) ON DELETE CASCADE,
    category_id UUID NOT NULL,  -- from catalog-service (logical reference)
    created_at  TIMESTAMPTZ DEFAULT now()
);
CREATE UNIQUE INDEX idx_provider_category ON provider_service.provider_services(provider_id, category_id);
CREATE INDEX idx_provider_services_provider_id ON provider_service.provider_services(provider_id);

CREATE TABLE provider_service.availability_slots (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    provider_id UUID NOT NULL REFERENCES provider_service.providers(id) ON DELETE CASCADE,
    day_of_week INT NOT NULL,  -- 1=Monday, 7=Sunday
    start_time  TIME NOT NULL,
    end_time    TIME NOT NULL,
    created_at  TIMESTAMPTZ DEFAULT now()
);
CREATE INDEX idx_availability_provider ON provider_service.availability_slots(provider_id);

CREATE TABLE provider_service.service_areas (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    provider_id UUID NOT NULL REFERENCES provider_service.providers(id) ON DELETE CASCADE,
    pincode     VARCHAR(20),
    city        VARCHAR(100),
    radius_km   NUMERIC(6,2),
    created_at  TIMESTAMPTZ DEFAULT now()
);
CREATE INDEX idx_service_areas_provider ON provider_service.service_areas(provider_id);
CREATE INDEX idx_service_areas_pincode ON provider_service.service_areas(pincode);
```

---

## 4. Catalog Service — Schema: `catalog_service`

| Table | Purpose |
|-------|--------|
| categories | Service categories (electrician, plumbing, cleaning, construction, labour) |
| services | Service types under a category (e.g. "Fan repair", "Tap fixing") with price and duration |

```sql
CREATE TABLE catalog_service.categories (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code        VARCHAR(50) NOT NULL UNIQUE,  -- ELECTRICIAN, PLUMBING, CLEANING, CONSTRUCTION, LABOUR
    name        VARCHAR(100) NOT NULL,
    description TEXT,
    created_at  TIMESTAMPTZ DEFAULT now(),
    updated_at  TIMESTAMPTZ DEFAULT now()
);
CREATE INDEX idx_categories_code ON catalog_service.categories(code);

CREATE TABLE catalog_service.services (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    category_id     UUID NOT NULL REFERENCES catalog_service.categories(id) ON DELETE CASCADE,
    code            VARCHAR(50) NOT NULL,
    name            VARCHAR(200) NOT NULL,
    description     TEXT,
    base_price      NUMERIC(12,2) NOT NULL,
    currency        VARCHAR(3) DEFAULT 'INR',
    estimated_mins  INT,
    created_at      TIMESTAMPTZ DEFAULT now(),
    updated_at      TIMESTAMPTZ DEFAULT now()
);
CREATE UNIQUE INDEX idx_services_category_code ON catalog_service.services(category_id, code);
CREATE INDEX idx_services_category_id ON catalog_service.services(category_id);
```

---

## 5. Booking Service — Schema: `booking_service`

| Table | Purpose |
|-------|--------|
| bookings | Core booking entity (customer_id, provider_id, service_id, status, slot, address_id) |
| booking_status_history | Status audit (REQUESTED → CONFIRMED → IN_PROGRESS → COMPLETED / CANCELLED) |

```sql
CREATE TABLE booking_service.bookings (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    customer_id     UUID NOT NULL,
    provider_id     UUID,
    service_id      UUID NOT NULL,
    address_id      UUID NOT NULL,
    status          VARCHAR(30) NOT NULL DEFAULT 'REQUESTED',
    scheduled_at    TIMESTAMPTZ NOT NULL,
    completed_at    TIMESTAMPTZ,
    total_amount    NUMERIC(12,2),
    currency        VARCHAR(3) DEFAULT 'INR',
    created_at      TIMESTAMPTZ DEFAULT now(),
    updated_at      TIMESTAMPTZ DEFAULT now()
);
CREATE INDEX idx_bookings_customer ON booking_service.bookings(customer_id);
CREATE INDEX idx_bookings_provider ON booking_service.bookings(provider_id);
CREATE INDEX idx_bookings_status ON booking_service.bookings(status);
CREATE INDEX idx_bookings_scheduled ON booking_service.bookings(scheduled_at);

CREATE TABLE booking_service.booking_status_history (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    booking_id  UUID NOT NULL REFERENCES booking_service.bookings(id) ON DELETE CASCADE,
    status      VARCHAR(30) NOT NULL,
    changed_at  TIMESTAMPTZ DEFAULT now()
);
CREATE INDEX idx_booking_status_history_booking ON booking_service.booking_status_history(booking_id);
```

---

## 6. Payment Service — Schema: `payment_service`

| Table | Purpose |
|-------|--------|
| transactions | Payment/refund transactions (booking_id, amount, status, gateway_ref) |
| refunds | Refund records linked to transaction |

```sql
CREATE TABLE payment_service.transactions (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    booking_id      UUID NOT NULL,
    amount          NUMERIC(12,2) NOT NULL,
    currency        VARCHAR(3) DEFAULT 'INR',
    status          VARCHAR(30) NOT NULL,  -- PENDING, COMPLETED, FAILED, REFUNDED
    payment_method  VARCHAR(50),
    gateway_ref     VARCHAR(255),
    paid_at         TIMESTAMPTZ,
    created_at      TIMESTAMPTZ DEFAULT now(),
    updated_at      TIMESTAMPTZ DEFAULT now()
);
CREATE INDEX idx_transactions_booking ON payment_service.transactions(booking_id);
CREATE INDEX idx_transactions_status ON payment_service.transactions(status);

CREATE TABLE payment_service.refunds (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    transaction_id  UUID NOT NULL REFERENCES payment_service.transactions(id) ON DELETE RESTRICT,
    amount          NUMERIC(12,2) NOT NULL,
    status          VARCHAR(30) NOT NULL,
    gateway_ref     VARCHAR(255),
    created_at      TIMESTAMPTZ DEFAULT now()
);
CREATE INDEX idx_refunds_transaction ON payment_service.refunds(transaction_id);
```

---

## 7. Review Service — Schema: `review_service`

| Table | Purpose |
|-------|--------|
| reviews | Rating + comment per booking (customer → provider) |
| provider_reputation | Aggregated score per provider (updated by app or batch) |

```sql
CREATE TABLE review_service.reviews (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    booking_id  UUID NOT NULL UNIQUE,
    provider_id UUID NOT NULL,
    customer_id UUID NOT NULL,
    rating      INT NOT NULL CHECK (rating >= 1 AND rating <= 5),
    comment     TEXT,
    created_at  TIMESTAMPTZ DEFAULT now()
);
CREATE INDEX idx_reviews_provider ON review_service.reviews(provider_id);
CREATE INDEX idx_reviews_booking ON review_service.reviews(booking_id);

CREATE TABLE review_service.provider_reputation (
    provider_id     UUID PRIMARY KEY,
    avg_rating      NUMERIC(3,2) NOT NULL,
    total_reviews   INT NOT NULL DEFAULT 0,
    updated_at      TIMESTAMPTZ DEFAULT now()
);
```

---

## 8. Notification Service — Schema: `notification_service`

| Table | Purpose |
|-------|--------|
| notification_log | Log of sent notifications (email, SMS, push) for idempotency and audit |

```sql
CREATE TABLE notification_service.notification_log (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id         UUID,
    channel         VARCHAR(20) NOT NULL,  -- EMAIL, SMS, PUSH
    recipient       VARCHAR(255) NOT NULL,
    template_id     VARCHAR(100),
    event_type      VARCHAR(100),
    reference_id    UUID,  -- e.g. booking_id
    status          VARCHAR(30) NOT NULL,
    sent_at         TIMESTAMPTZ,
    created_at      TIMESTAMPTZ DEFAULT now()
);
CREATE INDEX idx_notification_log_user ON notification_service.notification_log(user_id);
CREATE INDEX idx_notification_log_reference ON notification_service.notification_log(reference_id);
CREATE INDEX idx_notification_log_created ON notification_service.notification_log(created_at);
```

---

## 9. Admin Service

Admin Service does not own a dedicated domain schema; it **calls other services** (User, Provider, Booking, Payment, Review) via Feign and may use a small schema for admin users, audit logs, or feature flags if needed. For minimal setup, admin operations are performed through existing services with `ADMIN` role checks.

---

## ER Overview (Logical)

- **Auth** → User: one-to-one (auth_id ↔ user_service.customers.auth_id).
- **User** → Booking: one-to-many (customer_id).
- **Provider** → Booking: one-to-many (provider_id).
- **Catalog** → Booking: service_id references catalog_service.services.id (logical).
- **Booking** → Payment: one-to-many transactions.
- **Booking** → Review: one-to-one (one review per booking).
- **Provider** → Review: one-to-many; aggregated in provider_reputation.

All IDs are UUIDs; cross-service references are logical (no DB-level FK across schemas/databases).
