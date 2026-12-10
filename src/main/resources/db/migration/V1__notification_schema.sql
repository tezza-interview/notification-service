CREATE TABLE notification_templates (
    id UUID PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    channel VARCHAR(20) NOT NULL,
    subject VARCHAR(300),
    body_template TEXT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE notification_rules (
    id UUID PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    event_type VARCHAR(50) NOT NULL,
    product_id UUID,
    channel VARCHAR(20) NOT NULL,
    template_id UUID NOT NULL REFERENCES notification_templates(id),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE notification_deliveries (
    id UUID PRIMARY KEY,
    customer_id UUID NOT NULL,
    event_type VARCHAR(50) NOT NULL,
    channel VARCHAR(20) NOT NULL,
    template_id UUID,
    recipient VARCHAR(300) NOT NULL,
    subject VARCHAR(300),
    message TEXT NOT NULL,
    status VARCHAR(20) NOT NULL,
    attempt_count INT NOT NULL DEFAULT 0,
    failure_reason TEXT,
    event_id VARCHAR(100),
    created_at TIMESTAMPTZ NOT NULL,
    delivered_at TIMESTAMPTZ
);

CREATE INDEX idx_deliveries_customer ON notification_deliveries(customer_id);
CREATE INDEX idx_rules_event ON notification_rules(event_type);