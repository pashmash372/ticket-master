CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- One row per event: marks that allocation inventory has been provisioned
CREATE TABLE event_inventory_context (
                                         event_id        UUID PRIMARY KEY,
                                         venue_id        UUID         NOT NULL,
                                         title           VARCHAR(255),
                                         seat_count      INT          NOT NULL DEFAULT 0,
                                         created_at      TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- Runtime seat state per event
CREATE TABLE event_seats (
                             id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                             event_id        UUID         NOT NULL,
                             venue_seat_id   UUID         NOT NULL,
                             section_id      UUID         NOT NULL,
                             price_cents     BIGINT       NOT NULL,
                             currency        VARCHAR(8)   NOT NULL,
                             status          VARCHAR(16)  NOT NULL DEFAULT 'AVAILABLE',
                             locked_by       UUID,
                             lock_id         UUID,
                             lock_expires_at TIMESTAMPTZ,
                             booking_id      UUID,
                             updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
                             CONSTRAINT uk_event_seat UNIQUE (event_id, venue_seat_id),
                             CONSTRAINT ck_seat_status CHECK (status IN ('AVAILABLE','LOCKED','BOOKED')),
                             CONSTRAINT ck_locked_fields  CHECK (status <> 'LOCKED' OR (locked_by IS NOT NULL AND lock_id IS NOT NULL AND lock_expires_at IS NOT NULL)),
                             CONSTRAINT ck_booked_fields  CHECK (status <> 'BOOKED' OR booking_id IS NOT NULL)
);

CREATE INDEX idx_event_seats_event_status ON event_seats(event_id, status);
CREATE INDEX idx_event_seats_lock_id      ON event_seats(lock_id);

-- Idempotency for mutation operations (lock/confirm/release)
CREATE TABLE allocation_idempotency (
                                        id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                        idempotency_key VARCHAR(128) NOT NULL,
                                        operation       VARCHAR(32)  NOT NULL,
                                        request_hash    VARCHAR(128) NOT NULL,
                                        response_body   TEXT,
                                        created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
                                        CONSTRAINT uk_alloc_idem UNIQUE (idempotency_key, operation)
);