package com.chaurasia.booking.service;

import com.chaurasia.booking.entity.Booking.Status;
import com.chaurasia.booking.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class HoldExpiryService {

    private final BookingRepository bookingRepo;

    @Scheduled(fixedDelay = 900_000) // every 15 minutes
    @Transactional
    public int expireHolds() {
        var expired = bookingRepo.findByStatusAndHoldExpiresAtBefore(Status.HOLD, LocalDateTime.now());
        expired.forEach(b -> b.setStatus(Status.CANCELLED));
        bookingRepo.saveAll(expired);
        if (!expired.isEmpty()) log.info("Expired {} hold(s)", expired.size());
        return expired.size();
    }
}
