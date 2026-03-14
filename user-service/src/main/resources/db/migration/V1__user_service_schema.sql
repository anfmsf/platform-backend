CREATE SCHEMA IF NOT EXISTS user_service;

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
    type        VARCHAR(20) NOT NULL,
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
