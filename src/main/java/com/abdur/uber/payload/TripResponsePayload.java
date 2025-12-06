package com.abdur.uber.payload;

import com.abdur.uber.enums.TripStatus;
import com.abdur.uber.enums.VehicleCategory;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TripResponsePayload {

    private String tripId;

    private String riderAccountId;

    private String driverAccountId;

    private String originAddress;

    private String destinationAddress;

    private TripStatus tripStatus;

    private VehicleCategory vehicleCategory;

    private double estimatedDistanceKm;

    private double estimatedFare;

    private double finalFare;

    private LocalDateTime requestedAt;

    private LocalDateTime completedAt;

    private DriverInfoPayload driverInfo;

    private VehicleInfoPayload vehicleInfo;
}
