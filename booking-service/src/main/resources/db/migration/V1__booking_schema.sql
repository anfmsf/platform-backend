CREATE SCHEMA IF NOT EXISTS booking_service;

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
