package com.abdur.uber.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "driver_profiles")
public class DriverProfile {

    @Id
    private String profileId;

    private String userAccountId;

    private String licenseNumber;

    private String licenseExpiry;

    private double currentLatitude;

    private double currentLongitude;

    private boolean available;

    private double averageRating;

    private int totalTripsCompleted;

    private double totalEarnings;
}
