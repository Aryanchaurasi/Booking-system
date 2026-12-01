package com.chaurasia.booking.repository;

import com.chaurasia.booking.entity.Booking;
import com.chaurasia.booking.entity.Booking.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("SELECT b.eventDate FROM Booking b WHERE b.eventDate BETWEEN :start AND :end AND b.status IN ('HOLD','CONFIRMED')")
    List<LocalDate> findBookedDates(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT b FROM Booking b WHERE (:status IS NULL OR b.status = :status) AND (:start IS NULL OR b.eventDate >= :start) AND (:end IS NULL OR b.eventDate <= :end)")
    List<Booking> findByFilters(@Param("status") Status status, @Param("start") LocalDate start, @Param("end") LocalDate end);

    List<Booking> findByStatusAndHoldExpiresAtBefore(Status status, LocalDateTime now);
}
