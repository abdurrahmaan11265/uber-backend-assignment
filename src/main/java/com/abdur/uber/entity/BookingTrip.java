package com.abdur.uber.entity;

import com.abdur.uber.enums.TripStatus;
import com.abdur.uber.enums.VehicleCategory;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "booking_trips")
public class BookingTrip {

    @Id
    private String tripId;

    private String riderAccountId;

    private String driverAccountId;

    private String vehicleId;

    private String originAddress;

    private double originLatitude;

    private double originLongitude;

    private String destinationAddress;

    private double destinationLatitude;

    private double destinationLongitude;

    private TripStatus tripStatus;

    private VehicleCategory requestedCategory;

    private double estimatedDistanceKm;

    private double estimatedFare;

    private double finalFare;

    @CreatedDate
    private LocalDateTime requestedAt;

    private LocalDateTime confirmedAt;

    private LocalDateTime startedAt;

    private LocalDateTime completedAt;
}
