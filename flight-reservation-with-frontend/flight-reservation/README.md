# Flight Reservation System (backend)

Spring Boot 3.5, Java 21, Spring Data JPA, H2 database (nothing to install).

## Run
Open the folder in IntelliJ and run `FlightApplication`, or from a terminal with Maven installed:

    mvn spring-boot:run

The app starts on http://localhost:8080 and adds four sample flights, dated about a week after the first run.
To reset all data, stop the app and delete the `data` folder.

## API

| Feature | Method | URL |
|---|---|---|
| Search flights | GET | /api/flights/search?from=Delhi&to=Mumbai (optional &date=YYYY-MM-DD) |
| Available seats | GET | /api/flights/{id}/seats |
| Register passenger | POST | /api/passengers |
| Book ticket | POST | /api/bookings |
| Cancel ticket | POST | /api/bookings/{id}/cancel |
| Booking history | GET | /api/passengers/{id}/bookings |

## Try it in Postman (in this order)

1. GET http://localhost:8080/api/flights/search?from=Delhi&to=Mumbai
2. POST http://localhost:8080/api/passengers (Body > raw > JSON)

       {"name": "Test User", "email": "test@example.com", "phone": "9999999999"}

3. GET http://localhost:8080/api/flights/1/seats
4. POST http://localhost:8080/api/bookings

       {"passengerId": 1, "flightId": 1, "seatNumber": "3A"}

5. Send step 4 again: you should get 409 "Seat 3A is already booked".
6. POST http://localhost:8080/api/bookings/1/cancel
7. GET http://localhost:8080/api/passengers/1/bookings

## How the code is organised
- `controller`: receives HTTP requests
- `service`: booking rules (seat checks, cancel checks)
- `repository`: database access (Spring writes the queries from method names)
- `model`: database tables as Java classes

## Not included
There is no login, so anyone who can reach the API can view or cancel any booking.
Payment and admin screens for adding flights are also left out.

## Frontend
A single-page UI lives in `src/main/resources/static/index.html`. Spring Boot serves it automatically, so after
`mvn spring-boot:run` just open http://localhost:8080 (no separate server, no CORS setup).
It covers flight search, seat map, booking, cancelling and booking history. The signed-in passenger is remembered in the browser.
