package com.flyaway.repository;

import com.flyaway.model.Flight;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface FlightRepository extends JpaRepository<Flight, Long> {
    Optional<Flight> findByFlightNumber(String flightNumber);
    List<Flight> findByFlightNumberContainingIgnoreCase(String flightNumber);
    List<Flight> findByAirlineContainingIgnoreCase(String airline);
    List<Flight> findByDepartureTimeBetween(LocalDateTime start, LocalDateTime end);
}