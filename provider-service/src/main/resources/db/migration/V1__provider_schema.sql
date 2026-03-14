CREATE SCHEMA IF NOT EXISTS provider_service;

CREATE TABLE provider_service.providers (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    auth_id       UUID NOT NULL UNIQUE,
    business_name VARCHAR(255),
    first_name    VARCHAR(100) NOT NULL,
    last_name     VARCHAR(100),
    phone         VARCHAR(20) NOT NULL,
    email         VARCHAR(255),
    status        VARCHAR(30) DEFAULT 'PENDING_VERIFICATION',
    created_at    TIMESTAMPTZ DEFAULT now(),
    updated_at    TIMESTAMPTZ DEFAULT now()
);
CREATE INDEX idx_providers_auth_id ON provider_service.providers(auth_id);
