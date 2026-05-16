package com.flyaway.controller;

import com.flyaway.repository.BookingRepository;
import com.flyaway.repository.FlightRepository;
import com.flyaway.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class CleanupController {

    private final BookingRepository bookingRepository;
    private final FlightRepository flightRepository;
    private final UserRepository userRepository;

    @DeleteMapping("/cleanup")
    public ResponseEntity<?> cleanup() {
        bookingRepository.deleteAll();
        flightRepository.deleteAll();
        userRepository.deleteAll();
        return ResponseEntity.ok(Map.of("message", "Base de datos limpiada"));
    }
}