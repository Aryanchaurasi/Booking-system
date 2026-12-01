package com.chaurasia.booking.controller;

import com.chaurasia.booking.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/availability")
@RequiredArgsConstructor
public class AvailabilityController {

    private final BookingService bookingService;

    @GetMapping
    public Map<String, List<LocalDate>> availability(@RequestParam String month) {
        return Map.of("bookedDates", bookingService.getBookedDates(month));
    }
}
