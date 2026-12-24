package com.ticketrush.order;

import static org.assertj.core.api.Assertions.assertThat;

import com.ticketrush.TestcontainersConfiguration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class OrderConcurrencyTest {

    private static final int USERS = 50;

    @Autowired OrderService orderService;
    @Autowired JdbcClient jdbcClient;

    @Test
    void onlyOneUserCanBuyTheSameSeat() throws Exception {
        long eventId = jdbcClient
                .sql("INSERT INTO events (name) VALUES ('Test Event') RETURNING id")
                .query(Long.class)
                .single();
        long seatId = jdbcClient
                .sql("INSERT INTO seats (event_id, label) VALUES (:eventId, 'A1') RETURNING id")
                .param("eventId", eventId)
                .query(Long.class)
                .single();

        AtomicInteger success = new AtomicInteger();
        AtomicInteger conflict = new AtomicInteger();
        CountDownLatch startGun = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();

        try (ExecutorService pool = Executors.newFixedThreadPool(USERS)) {
            for (int i = 0; i < USERS; i++) {
                String userId = "user-" + i;
                futures.add(pool.submit(() -> {
                    startGun.await();
                    try {
                        orderService.create(new CreateOrderRequest(eventId, seatId, userId));
                        success.incrementAndGet();
                    } catch (SeatAlreadyTakenException e) {
                        conflict.incrementAndGet();
                    }
                    return null;
                }));
            }

            startGun.countDown();
            for (Future<?> future : futures) {
                future.get();
            }
        }

        assertThat(success.get()).isEqualTo(1);
        assertThat(conflict.get()).isEqualTo(USERS - 1);
        int orderCount = jdbcClient
                .sql("SELECT count(*) FROM orders WHERE event_id = :eventId AND seat_id = :seatId")
                .param("eventId", eventId)
                .param("seatId", seatId)
                .query(Integer.class)
                .single();
        assertThat(orderCount).isEqualTo(1);
    }
}
