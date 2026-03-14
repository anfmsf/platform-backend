CREATE SCHEMA IF NOT EXISTS payment_service;

CREATE TABLE payment_service.transactions (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    booking_id      UUID NOT NULL,
    amount          NUMERIC(12,2) NOT NULL,
    currency        VARCHAR(3) DEFAULT 'INR',
    status          VARCHAR(30) NOT NULL,
    payment_method  VARCHAR(50),
    gateway_ref     VARCHAR(255),
    paid_at         TIMESTAMPTZ,
    created_at      TIMESTAMPTZ DEFAULT now(),
    updated_at      TIMESTAMPTZ DEFAULT now()
);
CREATE INDEX idx_transactions_booking ON payment_service.transactions(booking_id);
