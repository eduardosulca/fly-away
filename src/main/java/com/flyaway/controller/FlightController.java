package com.flyaway.controller;

import com.flyaway.model.Flight;
import com.flyaway.service.FlightService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/flights")
@RequiredArgsConstructor
public class FlightController {

    private final FlightService flightService;

    @PostMapping("/create")
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body) {
        String flightNumber = (String) body.get("flightNumber");
        String airline = (String) body.get("airline");
        String origin = (String) body.get("origin");
        String destination = (String) body.get("destination");
        String departureTimeStr = (String) body.get("departureTime");
        String arrivalTimeStr = (String) body.get("arrivalTime");
        Object seatsObj = body.get("availableSeats");

        if (flightNumber == null || airline == null || origin == null ||
                destination == null || departureTimeStr == null ||
                arrivalTimeStr == null || seatsObj == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Todos los campos son requeridos"));
        }
        if (!flightNumber.matches("^[A-Z0-9]{1,6}$")) {
            return ResponseEntity.badRequest().body(Map.of("error", "Número de vuelo inválido"));
        }

        LocalDateTime departure = LocalDateTime.parse(departureTimeStr);
        LocalDateTime arrival = LocalDateTime.parse(arrivalTimeStr);

        if (!departure.isBefore(arrival)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Hora salida debe ser menor a hora llegada"));
        }

        int seats = Integer.parseInt(seatsObj.toString());
        if (seats <= 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "Asientos deben ser mayor a 0"));
        }

        try {
            Flight flight = flightService.create(Flight.builder()
                    .flightNumber(flightNumber)
                    .airline(airline)
                    .origin(origin)
                    .destination(destination)
                    .departureTime(departure)
                    .arrivalTime(arrival)
                    .availableSeats(seats)
                    .build());
            return ResponseEntity.ok(flight);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/search")
    public ResponseEntity<?> search(
            @RequestParam(required = false) String flightNumber,
            @RequestParam(required = false) String airline,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        LocalDateTime start = startDate != null ? LocalDateTime.parse(startDate) : null;
        LocalDateTime end = endDate != null ? LocalDateTime.parse(endDate) : null;

        List<Flight> flights = flightService.search(flightNumber, airline, start, end);
        return ResponseEntity.ok(flights);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getFlight(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(flightService.findById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}