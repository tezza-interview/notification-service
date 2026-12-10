ALTER TABLE notification_rules ADD COLUMN IF NOT EXISTS customer_segment VARCHAR(30);

CREATE TABLE customer_communication_preferences (
    customer_id UUID PRIMARY KEY,
    email_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    sms_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    push_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    preferred_channel VARCHAR(20),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);