package com.chaurasia.booking.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter @Setter
public class HoldRequest {

    @NotBlank
    private String customerName;

    @NotBlank
    @Pattern(regexp = "\\d{10,15}")
    private String phone;

    private String email;
    private String address;

    @NotNull
    @Future
    private LocalDate eventDate;

    @NotBlank
    private String eventType;

    @Min(1)
    private int guestCount;

    @DecimalMin("0.0")
    private BigDecimal totalAmount;
}
