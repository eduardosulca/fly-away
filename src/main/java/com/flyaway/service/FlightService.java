package com.flyaway.service;

import com.flyaway.model.Flight;
import com.flyaway.repository.FlightRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FlightService {

    private final FlightRepository flightRepository;

    public Flight create(Flight flight) {
        if (flightRepository.findByFlightNumber(flight.getFlightNumber()).isPresent()) {
            throw new RuntimeException("Número de vuelo ya existe");
        }
        return flightRepository.save(flight);
    }

    public Flight findById(Long id) {
        return flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vuelo no encontrado"));
    }

    public List<Flight> search(String flightNumber, String airline,
                               LocalDateTime start, LocalDateTime end) {
        if (flightNumber != null) {
            return flightRepository.findByFlightNumberContainingIgnoreCase(flightNumber);
        }
        if (airline != null) {
            return flightRepository.findByAirlineContainingIgnoreCase(airline);
        }
        if (start != null && end != null) {
            return flightRepository.findByDepartureTimeBetween(start, end);
        }
        return flightRepository.findAll();
    }
}