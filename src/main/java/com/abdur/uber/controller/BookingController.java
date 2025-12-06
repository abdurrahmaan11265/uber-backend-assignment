package com.abdur.uber.controller;

import com.abdur.uber.payload.BookingPayload;
import com.abdur.uber.payload.TripResponsePayload;
import com.abdur.uber.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trips")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/book")
    @PreAuthorize("hasRole('RIDER')")
    public ResponseEntity<TripResponsePayload> createBooking(
            @Valid @RequestBody BookingPayload payload) {
        TripResponsePayload response = bookingService.createBooking(payload);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/available")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<List<TripResponsePayload>> getAvailableTrips() {
        List<TripResponsePayload> trips = bookingService.getAvailableTrips();
        return ResponseEntity.ok(trips);
    }

    @PostMapping("/{tripId}/accept")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<TripResponsePayload> acceptTrip(
            @PathVariable String tripId) {
        TripResponsePayload response = bookingService.acceptTrip(tripId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{tripId}/start")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<TripResponsePayload> startTrip(
            @PathVariable String tripId) {
        TripResponsePayload response = bookingService.startTrip(tripId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{tripId}/complete")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<TripResponsePayload> completeTrip(
            @PathVariable String tripId) {
        TripResponsePayload response = bookingService.completeTrip(tripId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{tripId}/cancel")
    public ResponseEntity<TripResponsePayload> cancelTrip(
            @PathVariable String tripId) {
        TripResponsePayload response = bookingService.cancelTrip(tripId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/rider/history")
    @PreAuthorize("hasRole('RIDER')")
    public ResponseEntity<List<TripResponsePayload>> getRiderTrips() {
        List<TripResponsePayload> trips = bookingService.getRiderTrips();
        return ResponseEntity.ok(trips);
    }

    @GetMapping("/driver/history")
    @PreAuthorize("hasRole('DRIVER')")
    public ResponseEntity<List<TripResponsePayload>> getDriverTrips() {
        List<TripResponsePayload> trips = bookingService.getDriverTrips();
        return ResponseEntity.ok(trips);
    }
}
