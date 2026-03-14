CREATE SCHEMA IF NOT EXISTS catalog_service;

CREATE TABLE catalog_service.categories (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code        VARCHAR(50) NOT NULL UNIQUE,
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
