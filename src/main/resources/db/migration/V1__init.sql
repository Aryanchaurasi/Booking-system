CREATE TABLE customers (
    id         BIGSERIAL PRIMARY KEY,
    name       VARCHAR(150) NOT NULL,
    phone      VARCHAR(20)  NOT NULL UNIQUE,
    email      VARCHAR(150),
    address    TEXT
);

CREATE TABLE bookings (
    id               BIGSERIAL PRIMARY KEY,
    customer_id      BIGINT       NOT NULL REFERENCES customers(id),
    event_date       DATE         NOT NULL,
    event_type       VARCHAR(100) NOT NULL,
    guest_count      INT          NOT NULL,
    status           VARCHAR(20)  NOT NULL DEFAULT 'HOLD',
    total_amount     NUMERIC(12,2),
    hold_expires_at  TIMESTAMP,
    created_at       TIMESTAMP    NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_status CHECK (status IN ('HOLD','CONFIRMED','CANCELLED'))
);

-- Business rule: only one HOLD or CONFIRMED booking per date
CREATE UNIQUE INDEX one_booking_per_day ON bookings(event_date)
    WHERE status IN ('HOLD','CONFIRMED');

CREATE TABLE payments (
    id          BIGSERIAL PRIMARY KEY,
    booking_id  BIGINT        NOT NULL REFERENCES bookings(id),
    amount      NUMERIC(12,2) NOT NULL,
    mode        VARCHAR(20)   NOT NULL,
    paid_on     TIMESTAMP     NOT NULL DEFAULT NOW(),
    receipt_url VARCHAR(500),
    CONSTRAINT chk_mode CHECK (mode IN ('CASH','UPI','BANK'))
);
