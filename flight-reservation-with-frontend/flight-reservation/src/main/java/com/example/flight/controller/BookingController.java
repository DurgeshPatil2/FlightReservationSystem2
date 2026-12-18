package com.example.flight.controller;

import com.example.flight.model.Booking;
import com.example.flight.service.BookingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    public record BookingRequest(@NotNull Long passengerId,
                                 @NotNull Long flightId,
                                 @NotBlank String seatNumber) {
    }

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Booking book(@Valid @RequestBody BookingRequest request) {
        return bookingService.book(request.passengerId(), request.flightId(), request.seatNumber());
    }

    @PostMapping("/{id}/cancel")
    public Booking cancel(@PathVariable("id") Long id) {
        return bookingService.cancel(id);
    }
}
