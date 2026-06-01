CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE payments (
                          id                    UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                          user_id               UUID         NOT NULL,
                          event_id              UUID         NOT NULL,
                          lock_id               UUID         NOT NULL,
                          amount_minor          BIGINT       NOT NULL,
                          currency              VARCHAR(8)   NOT NULL,
                          provider              VARCHAR(32)  NOT NULL,
                          provider_order_id     VARCHAR(128),
                          provider_payment_id   VARCHAR(128),
                          status                VARCHAR(32)  NOT NULL DEFAULT 'INITIATED',
                          created_at            TIMESTAMPTZ  NOT NULL DEFAULT now(),
                          updated_at            TIMESTAMPTZ  NOT NULL DEFAULT now(),
                          CONSTRAINT ck_payment_status CHECK (status IN ('INITIATED','PROCESSING','SUCCESS','FAILED','CANCELLED')),
                          CONSTRAINT uk_provider_order   UNIQUE (provider, provider_order_id),
                          CONSTRAINT uk_provider_payment UNIQUE (provider, provider_payment_id)
);

CREATE INDEX idx_payments_user  ON payments(user_id);
CREATE INDEX idx_payments_lock  ON payments(lock_id);

CREATE TABLE payment_idempotency (
                                     id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                     user_id         UUID         NOT NULL,
                                     idempotency_key VARCHAR(128) NOT NULL,
                                     payment_id      UUID         NOT NULL,
                                     created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
                                     CONSTRAINT uk_pay_idem UNIQUE (user_id, idempotency_key)
);

CREATE TABLE processed_webhooks (
                                    id                 UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                    provider           VARCHAR(32)  NOT NULL,
                                    provider_event_id  VARCHAR(128) NOT NULL,
                                    payment_id         UUID,
                                    received_at        TIMESTAMPTZ  NOT NULL DEFAULT now(),
                                    CONSTRAINT uk_webhook UNIQUE (provider, provider_event_id)
);