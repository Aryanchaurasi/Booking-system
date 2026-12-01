package com.chaurasia.booking.controller;

import com.chaurasia.booking.service.HoldExpiryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/internal")
@RequiredArgsConstructor
public class InternalController {

    private final HoldExpiryService holdExpiryService;

    @PostMapping("/expire-holds")
    public Map<String, Integer> expireHolds() {
        return Map.of("expired", holdExpiryService.expireHolds());
    }
}
