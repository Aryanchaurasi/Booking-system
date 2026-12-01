package com.chaurasia.booking;

import com.chaurasia.booking.dto.HoldRequest;
import com.chaurasia.booking.service.BookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("local")
class ConcurrencyTest {

    @Autowired
    BookingService bookingService;

    @Test
    void onlyOneHoldSucceedsForSameDate() throws InterruptedException {
        LocalDate targetDate = LocalDate.now().plusDays(30);

        HoldRequest req1 = buildRequest("9000000001", targetDate);
        HoldRequest req2 = buildRequest("9000000002", targetDate);

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch go = new CountDownLatch(1);

        AtomicInteger successes = new AtomicInteger();
        AtomicInteger conflicts = new AtomicInteger();
        List<Future<?>> futures = new ArrayList<>();

        for (HoldRequest req : List.of(req1, req2)) {
            futures.add(pool.submit(() -> {
                ready.countDown();
                try {
                    go.await();
                    bookingService.createHold(req);
                    successes.incrementAndGet();
                } catch (Exception e) {
                    // DateAlreadyBookedException or DataIntegrityViolationException
                    conflicts.incrementAndGet();
                }
            }));
        }

        ready.await();
        go.countDown(); // fire both at the same time

        pool.shutdown();
        pool.awaitTermination(10, TimeUnit.SECONDS);

        assertThat(successes.get()).isEqualTo(1);
        assertThat(conflicts.get()).isEqualTo(1);
    }

    private HoldRequest buildRequest(String phone, LocalDate date) {
        HoldRequest r = new HoldRequest();
        r.setCustomerName("Test Customer");
        r.setPhone(phone);
        r.setEventDate(date);
        r.setEventType("Wedding");
        r.setGuestCount(200);
        r.setTotalAmount(new BigDecimal("50000"));
        return r;
    }
}
