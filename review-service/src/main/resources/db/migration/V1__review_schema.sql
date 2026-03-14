CREATE SCHEMA IF NOT EXISTS review_service;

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
