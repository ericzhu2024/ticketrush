CREATE TABLE events (
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name TEXT NOT NULL
);

CREATE TABLE seats (
    id       BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    event_id BIGINT NOT NULL REFERENCES events (id),
    label    TEXT   NOT NULL,
    CONSTRAINT uq_seats_event_label UNIQUE (event_id, label),
    CONSTRAINT uq_seats_event_id UNIQUE (event_id, id)
);

CREATE TABLE orders (
    id         UUID PRIMARY KEY,
    event_id   BIGINT NOT NULL,
    seat_id    BIGINT NOT NULL,
    user_id    TEXT   NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT fk_orders_seat
        FOREIGN KEY (event_id, seat_id) REFERENCES seats (event_id, id),
    -- TODO: 你来写。保证同一活动的同一座位最多只有一个订单
    CONSTRAINT uq_orders_event_seat UNIQUE (event_id, seat_id)
);
