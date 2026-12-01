package com.chaurasia.booking.controller;

import com.chaurasia.booking.dto.BookingResponse;
import com.chaurasia.booking.dto.HoldRequest;
import com.chaurasia.booking.dto.PaymentRequest;
import com.chaurasia.booking.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/hold")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse hold(@Valid @RequestBody HoldRequest req) {
        return bookingService.createHold(req);
    }

    @PostMapping("/{id}/confirm")
    public BookingResponse confirm(@PathVariable Long id) {
        return bookingService.confirm(id);
    }

    @PostMapping("/{id}/cancel")
    public BookingResponse cancel(@PathVariable Long id) {
        return bookingService.cancel(id);
    }

    @GetMapping
    public List<BookingResponse> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String month) {
        return bookingService.list(status, month);
    }

    @PostMapping("/{id}/payments")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse addPayment(@PathVariable Long id,
                                      @Valid @RequestBody PaymentRequest req) {
        return bookingService.addPayment(id, req);
    }
}
