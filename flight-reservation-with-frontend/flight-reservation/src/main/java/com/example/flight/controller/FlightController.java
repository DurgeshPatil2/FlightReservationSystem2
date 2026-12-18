package com.example.flight.controller;

import com.example.flight.model.Flight;
import com.example.flight.repository.FlightRepository;
import com.example.flight.service.BookingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/flights")
public class FlightController {

    private final FlightRepository flights;
    private final BookingService bookingService;

    public FlightController(FlightRepository flights, BookingService bookingService) {
        this.flights = flights;
        this.bookingService = bookingService;
    }

    // GET /api/flights/search?from=Delhi&to=Mumbai&date=2026-12-17 (date is optional)
    @GetMapping("/search")
    public List<Flight> search(@RequestParam("from") String from,
                               @RequestParam("to") String to,
                               @RequestParam(name = "date", required = false) LocalDate date) {
        return flights.findBySourceIgnoreCaseAndDestinationIgnoreCaseOrderByDepartureTime(from, to)
                .stream()
                .filter(f -> date == null || f.getDepartureTime().toLocalDate().equals(date))
                .toList();
    }

    @GetMapping("/{id}/seats")
    public List<String> availableSeats(@PathVariable("id") Long id) {
        return bookingService.availableSeats(id);
    }
}
