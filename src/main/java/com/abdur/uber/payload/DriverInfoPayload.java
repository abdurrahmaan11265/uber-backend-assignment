package com.abdur.uber.payload;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DriverInfoPayload {

    private String driverName;

    private String phoneNumber;

    private double averageRating;

    private int totalTrips;

    private double currentLatitude;

    private double currentLongitude;
}
