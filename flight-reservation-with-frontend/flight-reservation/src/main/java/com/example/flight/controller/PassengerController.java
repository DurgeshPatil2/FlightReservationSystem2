package com.example.flight.controller;

import com.example.flight.model.Booking;
import com.example.flight.model.Passenger;
import com.example.flight.repository.PassengerRepository;
import com.example.flight.service.BookingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/passengers")
public class PassengerController {

    // What the client sends when registering
    public record RegisterRequest(@NotBlank String name,
                                  @NotBlank @Email String email,
                                  @NotBlank String phone) {
    }

    private final PassengerRepository passengers;
    private final BookingService bookingService;

    public PassengerController(PassengerRepository passengers, BookingService bookingService) {
        this.passengers = passengers;
        this.bookingService = bookingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Passenger register(@Valid @RequestBody RegisterRequest request) {
        if (passengers.existsByEmailIgnoreCase(request.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
        }
        return passengers.save(new Passenger(request.name(), request.email(), request.phone()));
    }

    // Booking history, newest first
    @GetMapping("/{id}/bookings")
    public List<Booking> history(@PathVariable("id") Long id) {
        return bookingService.history(id);
    }
}
