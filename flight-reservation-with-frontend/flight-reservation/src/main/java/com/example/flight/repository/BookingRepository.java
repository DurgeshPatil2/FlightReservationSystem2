package com.example.flight.repository;

import com.example.flight.model.Booking;
import com.example.flight.model.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    boolean existsByFlightIdAndSeatNumberAndStatus(Long flightId, String seatNumber, BookingStatus status);

    List<Booking> findByFlightIdAndStatus(Long flightId, BookingStatus status);

    List<Booking> findByPassengerIdOrderByBookedAtDesc(Long passengerId);
}
