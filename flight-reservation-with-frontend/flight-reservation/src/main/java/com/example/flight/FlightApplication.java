package com.example.flight;

import com.example.flight.model.Flight;
import com.example.flight.repository.FlightRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;
import java.util.List;

@SpringBootApplication
public class FlightApplication {

    public static void main(String[] args) {
        SpringApplication.run(FlightApplication.class, args);
    }

    // Adds sample flights the first time the app starts
    @Bean
    CommandLineRunner seedFlights(FlightRepository flights) {
        return args -> {
            if (flights.count() > 0) {
                return;
            }
            LocalDate day = LocalDate.now().plusDays(7);
            flights.saveAll(List.of(
                    new Flight("AI101", "Delhi", "Mumbai", day.atTime(6, 0), 5500, 60),
                    new Flight("6E202", "Delhi", "Mumbai", day.atTime(18, 30), 4800, 60),
                    new Flight("AI303", "Mumbai", "Bangalore", day.atTime(9, 15), 4200, 30),
                    new Flight("6E404", "Delhi", "Bangalore", day.plusDays(1).atTime(14, 0), 6100, 60)
            ));
        };
    }
}
