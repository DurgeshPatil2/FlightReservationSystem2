package com.example.flight.service;

import com.example.flight.model.Booking;
import com.example.flight.model.BookingStatus;
import com.example.flight.model.Flight;
import com.example.flight.model.Passenger;
import com.example.flight.repository.BookingRepository;
import com.example.flight.repository.FlightRepository;
import com.example.flight.repository.PassengerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class BookingService {

    private static final String SEAT_LETTERS = "ABCDEF";

    private final BookingRepository bookings;
    private final FlightRepository flights;
    private final PassengerRepository passengers;

    public BookingService(BookingRepository bookings, FlightRepository flights,
                          PassengerRepository passengers) {
        this.bookings = bookings;
        this.flights = flights;
        this.passengers = passengers;
    }

    public List<String> availableSeats(Long flightId) {
        Flight flight = flights.findById(flightId)
                .orElseThrow(() -> notFound("Flight not found"));

        Set<String> taken = bookings.findByFlightIdAndStatus(flightId, BookingStatus.BOOKED)
                .stream()
                .map(Booking::getSeatNumber)
                .collect(Collectors.toSet());

        return allSeats(flight).stream()
                .filter(seat -> !taken.contains(seat))
                .toList();
    }

    @Transactional
    public Booking book(Long passengerId, Long flightId, String seatNumber) {
        Passenger passenger = passengers.findById(passengerId)
                .orElseThrow(() -> notFound("Passenger not found"));
        Flight flight = flights.findByIdForUpdate(flightId)
                .orElseThrow(() -> notFound("Flight not found"));
        String seat = seatNumber.trim().toUpperCase();

        if (flight.getDepartureTime().isBefore(LocalDateTime.now())) {
            throw error(HttpStatus.CONFLICT, "Flight has already departed");
        }
        if (!allSeats(flight).contains(seat)) {
            throw error(HttpStatus.BAD_REQUEST, "Seat " + seat + " does not exist on this flight");
        }
        if (bookings.existsByFlightIdAndSeatNumberAndStatus(flightId, seat, BookingStatus.BOOKED)) {
            throw error(HttpStatus.CONFLICT, "Seat " + seat + " is already booked");
        }
        return bookings.save(new Booking(passenger, flight, seat));
    }

    @Transactional
    public Booking cancel(Long bookingId) {
        Booking booking = bookings.findById(bookingId)
                .orElseThrow(() -> notFound("Booking not found"));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw error(HttpStatus.CONFLICT, "Booking is already cancelled");
        }
        if (booking.getFlight().getDepartureTime().isBefore(LocalDateTime.now())) {
            throw error(HttpStatus.CONFLICT, "Flight has already departed");
        }
        booking.cancel(); // saved automatically when the transaction ends
        return booking;
    }

    public List<Booking> history(Long passengerId) {
        if (!passengers.existsById(passengerId)) {
            throw notFound("Passenger not found");
        }
        return bookings.findByPassengerIdOrderByBookedAtDesc(passengerId);
    }

    // Seats are 1A..1F, 2A..2F and so on, up to the flight's seat count
    private List<String> allSeats(Flight flight) {
        List<String> seats = new ArrayList<>();
        for (int i = 0; i < flight.getTotalSeats(); i++) {
            int row = i / SEAT_LETTERS.length() + 1;
            char letter = SEAT_LETTERS.charAt(i % SEAT_LETTERS.length());
            seats.add("" + row + letter);
        }
        return seats;
    }

    private ResponseStatusException notFound(String message) {
        return error(HttpStatus.NOT_FOUND, message);
    }

    private ResponseStatusException error(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }
}
