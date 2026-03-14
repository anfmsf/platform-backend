-- Which catalog categories a provider offers (e.g. electrician, plumbing)
CREATE TABLE provider_service.provider_services (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    provider_id UUID NOT NULL REFERENCES provider_service.providers(id) ON DELETE CASCADE,
    category_id UUID NOT NULL,
    created_at  TIMESTAMPTZ DEFAULT now()
);
CREATE UNIQUE INDEX idx_provider_category ON provider_service.provider_services(provider_id, category_id);
CREATE INDEX idx_provider_services_provider_id ON provider_service.provider_services(provider_id);

-- Availability windows: day of week (1=Monday, 7=Sunday), time range
CREATE TABLE provider_service.availability_slots (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    provider_id UUID NOT NULL REFERENCES provider_service.providers(id) ON DELETE CASCADE,
    day_of_week INT NOT NULL,
    start_time  TIME NOT NULL,
    end_time    TIME NOT NULL,
    created_at  TIMESTAMPTZ DEFAULT now()
);
CREATE INDEX idx_availability_provider ON provider_service.availability_slots(provider_id);

-- Pincodes/cities the provider serves
CREATE TABLE provider_service.service_areas (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    provider_id UUID NOT NULL REFERENCES provider_service.providers(id) ON DELETE CASCADE,
    pincode     VARCHAR(20) NOT NULL,
    city        VARCHAR(100),
    created_at  TIMESTAMPTZ DEFAULT now()
);
CREATE INDEX idx_service_areas_provider ON provider_service.service_areas(provider_id);
CREATE INDEX idx_service_areas_pincode ON provider_service.service_areas(pincode);
