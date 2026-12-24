package com.ticketrush.order;

import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class OrderRepository {

    private final JdbcClient jdbcClient;

    public OrderRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public void insert(UUID orderId, long eventId, long seatId, String userId) {
        jdbcClient.sql("""
            INSERT INTO orders (id, event_id, seat_id, user_id)
            VALUES (:id, :event_id, :seat_id, :user_id)
            """)
                .param("id", orderId)
                .param("event_id", eventId)
                .param("seat_id", seatId)
                .param("user_id", userId)
                .update();
    }
}
