CREATE EXTENSION IF NOT EXISTS pgcrypto;
CREATE EXTENSION IF NOT EXISTS citext;

-- VENUES
CREATE TABLE venues (
                        id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                        name        VARCHAR(255) NOT NULL,
                        city        VARCHAR(128) NOT NULL,
                        address     TEXT,
                        created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX uk_venue_name_per_city ON venues (LOWER(name), LOWER(city));

-- VENUE SECTIONS
CREATE TABLE venue_sections (
                                id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                venue_id    UUID NOT NULL REFERENCES venues(id) ON DELETE CASCADE,
                                name        VARCHAR(128) NOT NULL,
                                sort_order  INT NOT NULL DEFAULT 0,
                                CONSTRAINT uk_section_name_per_venue UNIQUE (venue_id, name)
);

-- VENUE SEATS
CREATE TABLE venue_seats (
                             id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                             venue_id    UUID NOT NULL REFERENCES venues(id) ON DELETE CASCADE,
                             section_id  UUID NOT NULL REFERENCES venue_sections(id) ON DELETE CASCADE,
                             seat_code   VARCHAR(32)  NOT NULL,
                             row_label   VARCHAR(16)  NOT NULL,
                             seat_number INT          NOT NULL,
                             CONSTRAINT uk_seat_code_per_venue UNIQUE (venue_id, seat_code)
);
CREATE INDEX idx_seats_section ON venue_seats(section_id);

-- EVENTS
CREATE TABLE events (
                        id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                        organiser_id    UUID NOT NULL,
                        organiser_email VARCHAR(255) NOT NULL,
                        venue_id        UUID NOT NULL REFERENCES venues(id),
                        title           VARCHAR(255) NOT NULL,
                        category        VARCHAR(64),
                        status          VARCHAR(32)  NOT NULL DEFAULT 'DRAFT',
                        starts_at       TIMESTAMPTZ NOT NULL,
                        ends_at         TIMESTAMPTZ NOT NULL,
                        created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
                        CONSTRAINT ck_event_status CHECK (status IN ('DRAFT','PUBLISHED','CANCELLED'))
);
CREATE INDEX idx_events_organiser ON events(organiser_id);
CREATE INDEX idx_events_status    ON events(status);

-- EVENT SECTION PRICING
CREATE TABLE event_section_pricing (
                                       id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                       event_id    UUID NOT NULL REFERENCES events(id) ON DELETE CASCADE,
                                       section_id  UUID NOT NULL,
                                       price_cents BIGINT NOT NULL CHECK (price_cents >= 0),
                                       currency    VARCHAR(8) NOT NULL DEFAULT 'INR',
                                       CONSTRAINT uk_pricing_event_section UNIQUE (event_id, section_id)
);

-- EVENT SEATS (the initialized inventory snapshot per event)
CREATE TABLE event_seats (
                             id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                             event_id        UUID NOT NULL REFERENCES events(id) ON DELETE CASCADE,
                             venue_seat_id   UUID NOT NULL,
                             section_id      UUID NOT NULL,
                             price_cents     BIGINT NOT NULL,
                             currency        VARCHAR(8) NOT NULL,
                             CONSTRAINT uk_event_seat UNIQUE (event_id, venue_seat_id)
);
CREATE INDEX idx_event_seats_event ON event_seats(event_id);