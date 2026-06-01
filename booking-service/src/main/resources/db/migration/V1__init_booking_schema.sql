CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE bookings (
                          id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                          payment_id          UUID         NOT NULL,
                          user_id             UUID         NOT NULL,
                          event_id            UUID         NOT NULL,
                          lock_id             UUID         NOT NULL,
                          status              VARCHAR(32)  NOT NULL DEFAULT 'PENDING',
                          total_amount_minor  BIGINT       NOT NULL,
                          currency            VARCHAR(8)   NOT NULL,
                          created_at          TIMESTAMPTZ  NOT NULL DEFAULT now(),
                          updated_at          TIMESTAMPTZ  NOT NULL DEFAULT now(),
                          CONSTRAINT uk_booking_payment UNIQUE (payment_id),
                          CONSTRAINT ck_booking_status  CHECK (status IN ('PENDING','CONFIRMED','CANCELLED','FAILED'))
);
CREATE INDEX idx_bookings_user  ON bookings(user_id);
CREATE INDEX idx_bookings_event ON bookings(event_id);

CREATE TABLE booking_items (
                               id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                               booking_id      UUID         NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
                               event_seat_id   UUID         NOT NULL,
                               section_id      UUID         NOT NULL,
                               price_minor     BIGINT       NOT NULL,
                               CONSTRAINT uk_booking_item UNIQUE (booking_id, event_seat_id)
);
CREATE INDEX idx_items_booking ON booking_items(booking_id);

CREATE TABLE tickets (
                         id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                         booking_id          UUID         NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
                         booking_item_id     UUID         NOT NULL REFERENCES booking_items(id) ON DELETE CASCADE,
                         ticket_number       VARCHAR(64)  NOT NULL,
                         ticket_code         VARCHAR(128) NOT NULL,
                         status              VARCHAR(32)  NOT NULL DEFAULT 'ISSUED',
                         created_at          TIMESTAMPTZ  NOT NULL DEFAULT now(),
                         CONSTRAINT uk_ticket_number UNIQUE (ticket_number),
                         CONSTRAINT uk_ticket_code   UNIQUE (ticket_code),
                         CONSTRAINT uk_ticket_item   UNIQUE (booking_item_id),
                         CONSTRAINT ck_ticket_status CHECK (status IN ('ISSUED','SCANNED','CANCELLED'))
);
CREATE INDEX idx_tickets_booking ON tickets(booking_id);

CREATE TABLE booking_fulfillment_requests (
                                              id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                              payment_id      UUID         NOT NULL,
                                              user_id         UUID         NOT NULL,
                                              event_id        UUID         NOT NULL,
                                              lock_id         UUID         NOT NULL,
                                              booking_id      UUID,
                                              status          VARCHAR(32)  NOT NULL DEFAULT 'RECEIVED',
                                              last_error      TEXT,
                                              received_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
                                              completed_at    TIMESTAMPTZ,
                                              CONSTRAINT uk_fulfillment_payment UNIQUE (payment_id),
                                              CONSTRAINT ck_fulfillment_status  CHECK (status IN ('RECEIVED','PROCESSING','COMPLETED','FAILED'))
);