package com.flyaway.service;

import com.flyaway.model.Booking;
import com.flyaway.model.Flight;
import com.flyaway.model.User;
import com.flyaway.repository.BookingRepository;
import com.flyaway.repository.FlightRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final FlightRepository flightRepository;
    private final UserService userService;

    public Booking book(Long flightId, String email) {
        User user = userService.findByEmail(email);
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new RuntimeException("Vuelo no encontrado"));

        if (flight.getAvailableSeats() <= 0) {
            throw new RuntimeException("No hay asientos disponibles");
        }

        if (flight.getDepartureTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("No se puede reservar vuelos pasados o en tránsito");
        }

        flight.setAvailableSeats(flight.getAvailableSeats() - 1);
        flightRepository.save(flight);

        Booking booking = Booking.builder()
                .user(user)
                .flight(flight)
                .bookingDate(LocalDateTime.now())
                .build();

        return bookingRepository.save(booking);
    }

    public Booking findById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));
    }
}