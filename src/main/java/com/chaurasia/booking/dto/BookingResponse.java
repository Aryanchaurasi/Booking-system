package com.chaurasia.booking.dto;

import com.chaurasia.booking.entity.Booking;
import com.chaurasia.booking.entity.Booking.Status;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
public class BookingResponse {

    private final Long id;
    private final Long customerId;
    private final String customerName;
    private final String phone;
    private final LocalDate eventDate;
    private final String eventType;
    private final int guestCount;
    private final Status status;
    private final BigDecimal totalAmount;
    private final LocalDateTime holdExpiresAt;
    private final LocalDateTime createdAt;

    public BookingResponse(Booking b) {
        this.id = b.getId();
        this.customerId = b.getCustomer().getId();
        this.customerName = b.getCustomer().getName();
        this.phone = b.getCustomer().getPhone();
        this.eventDate = b.getEventDate();
        this.eventType = b.getEventType();
        this.guestCount = b.getGuestCount();
        this.status = b.getStatus();
        this.totalAmount = b.getTotalAmount();
        this.holdExpiresAt = b.getHoldExpiresAt();
        this.createdAt = b.getCreatedAt();
    }
}
