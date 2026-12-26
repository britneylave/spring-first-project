CREATE TABLE slots (
    slot_id            UUID PRIMARY KEY,
    postcode           VARCHAR(16) NOT NULL,
    warehouse_code     VARCHAR(16) NOT NULL,
    start_at           TIMESTAMPTZ NOT NULL,
    end_at             TIMESTAMPTZ NOT NULL,
    total_capacity     INT NOT NULL,
    remaining_capacity INT NOT NULL
);

CREATE TABLE bookings (
    booking_id  UUID PRIMARY KEY,
    order_id    UUID NOT NULL,
    customer_id VARCHAR(64) NOT NULL,
    slot_id     UUID NOT NULL REFERENCES slots(slot_id),
    state       VARCHAR(20) NOT NULL,
    start_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    end_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX idx_bookings_one_active_per_order
    ON bookings (order_id)
    WHERE state = 'ACTIVE';
