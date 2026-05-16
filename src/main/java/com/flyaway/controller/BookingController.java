package com.flyaway.controller;

import com.flyaway.model.Booking;
import com.flyaway.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/flights/book")
    public ResponseEntity<?> book(@RequestBody Map<String, Object> body) {
        Object flightIdObj = body.get("flightId");
        if (flightIdObj == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "flightId es requerido"));
        }

        Long flightId = Long.parseLong(flightIdObj.toString());
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        try {
            Booking booking = bookingService.book(flightId, email);
            return ResponseEntity.ok(Map.of(
                    "id", booking.getId(),
                    "flightId", booking.getFlight().getId(),
                    "flightNumber", booking.getFlight().getFlightNumber(),
                    "userId", booking.getUser().getId(),
                    "firstName", booking.getUser().getFirstName(),
                    "lastName", booking.getUser().getLastName(),
                    "bookingDate", booking.getBookingDate().toString()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping({"/flight/book/{id}", "/flights/book/{id}"})
    public ResponseEntity<?> getBooking(@PathVariable Long id) {
        try {
            Booking booking = bookingService.findById(id);
            return ResponseEntity.ok(Map.of(
                    "id", booking.getId(),
                    "flightId", booking.getFlight().getId(),
                    "flightNumber", booking.getFlight().getFlightNumber(),
                    "userId", booking.getUser().getId(),
                    "firstName", booking.getUser().getFirstName(),
                    "lastName", booking.getUser().getLastName(),
                    "bookingDate", booking.getBookingDate().toString()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}