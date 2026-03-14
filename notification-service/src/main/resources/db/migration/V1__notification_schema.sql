CREATE SCHEMA IF NOT EXISTS notification_service;

CREATE TABLE notification_service.notification_log (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id         UUID,
    channel         VARCHAR(20) NOT NULL,
    recipient       VARCHAR(255) NOT NULL,
    template_id     VARCHAR(100),
    event_type      VARCHAR(100),
    reference_id    UUID,
    status          VARCHAR(30) NOT NULL,
    sent_at         TIMESTAMPTZ,
    created_at      TIMESTAMPTZ DEFAULT now()
);
CREATE INDEX idx_notification_log_user ON notification_service.notification_log(user_id);
CREATE INDEX idx_notification_log_reference ON notification_service.notification_log(reference_id);
