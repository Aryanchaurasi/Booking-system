package com.chaurasia.booking.service;

import com.chaurasia.booking.dto.BookingResponse;
import com.chaurasia.booking.dto.HoldRequest;
import com.chaurasia.booking.dto.PaymentRequest;
import com.chaurasia.booking.entity.Booking;
import com.chaurasia.booking.entity.Booking.Status;
import com.chaurasia.booking.entity.Customer;
import com.chaurasia.booking.entity.Payment;
import com.chaurasia.booking.exception.DateAlreadyBookedException;
import com.chaurasia.booking.repository.BookingRepository;
import com.chaurasia.booking.repository.CustomerRepository;
import com.chaurasia.booking.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepo;
    private final CustomerRepository customerRepo;
    private final PaymentRepository paymentRepo;

    public List<LocalDate> getBookedDates(String month) {
        YearMonth ym = YearMonth.parse(month);
        return bookingRepo.findBookedDates(ym.atDay(1), ym.atEndOfMonth());
    }

    @Transactional
    public BookingResponse createHold(HoldRequest req) {
        // Pre-check for a friendly error; DB index is the real guard for races
        boolean alreadyBooked = !bookingRepo.findBookedDates(req.getEventDate(), req.getEventDate()).isEmpty();
        if (alreadyBooked) throw new DateAlreadyBookedException();

        Customer customer = customerRepo.findByPhone(req.getPhone())
                .orElseGet(() -> {
                    Customer c = new Customer();
                    c.setName(req.getCustomerName());
                    c.setPhone(req.getPhone());
                    c.setEmail(req.getEmail());
                    c.setAddress(req.getAddress());
                    return customerRepo.save(c);
                });

        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setEventDate(req.getEventDate());
        booking.setEventType(req.getEventType());
        booking.setGuestCount(req.getGuestCount());
        booking.setTotalAmount(req.getTotalAmount());
        booking.setStatus(Status.HOLD);
        booking.setHoldExpiresAt(LocalDateTime.now().plusHours(48));

        return new BookingResponse(bookingRepo.save(booking));
    }

    @Transactional
    public BookingResponse confirm(Long id) {
        Booking booking = getOrThrow(id);
        if (booking.getStatus() != Status.HOLD)
            throw new IllegalStateException("Only HOLD bookings can be confirmed.");
        booking.setStatus(Status.CONFIRMED);
        booking.setHoldExpiresAt(null);
        return new BookingResponse(bookingRepo.save(booking));
    }

    @Transactional
    public BookingResponse cancel(Long id) {
        Booking booking = getOrThrow(id);
        if (booking.getStatus() == Status.CANCELLED)
            throw new IllegalStateException("Booking is already cancelled.");
        booking.setStatus(Status.CANCELLED);
        return new BookingResponse(bookingRepo.save(booking));
    }

    public List<BookingResponse> list(String statusStr, String month) {
        Status status = statusStr != null ? Status.valueOf(statusStr.toUpperCase()) : null;
        LocalDate start = null, end = null;
        if (month != null) {
            YearMonth ym = YearMonth.parse(month);
            start = ym.atDay(1);
            end = ym.atEndOfMonth();
        }
        return bookingRepo.findByFilters(status, start, end).stream()
                .map(BookingResponse::new).toList();
    }

    @Transactional
    public BookingResponse addPayment(Long bookingId, PaymentRequest req) {
        Booking booking = getOrThrow(bookingId);
        if (booking.getStatus() == Status.CANCELLED)
            throw new IllegalStateException("Cannot add payment to a cancelled booking.");

        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setAmount(req.getAmount());
        payment.setMode(req.getMode());
        payment.setReceiptUrl(req.getReceiptUrl());
        paymentRepo.save(payment);

        return new BookingResponse(booking);
    }

    private Booking getOrThrow(Long id) {
        return bookingRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Booking not found: " + id));
    }
}
