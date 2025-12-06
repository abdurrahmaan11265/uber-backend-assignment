package com.abdur.uber.service;

import com.abdur.uber.enums.VehicleCategory;
import org.springframework.stereotype.Service;

@Service
public class FareCalculatorService {

    private static final double BASE_FARE_ECONOMY = 2.50;
    private static final double BASE_FARE_COMFORT = 4.00;
    private static final double BASE_FARE_PREMIUM = 6.50;
    private static final double BASE_FARE_XL = 5.00;
    private static final double BASE_FARE_BIKE = 1.50;

    private static final double PER_KM_ECONOMY = 1.20;
    private static final double PER_KM_COMFORT = 1.80;
    private static final double PER_KM_PREMIUM = 2.50;
    private static final double PER_KM_XL = 2.00;
    private static final double PER_KM_BIKE = 0.80;

    private static final double BOOKING_FEE = 1.00;
    private static final double MINIMUM_FARE = 5.00;

    public double calculateEstimatedFare(double distanceKm, VehicleCategory category) {
        double baseFare = getBaseFare(category);
        double perKmRate = getPerKmRate(category);

        double calculatedFare = baseFare + (distanceKm * perKmRate) + BOOKING_FEE;

        return Math.max(calculatedFare, MINIMUM_FARE);
    }

    public double calculateDistanceKm(double originLat, double originLng,
                                       double destLat, double destLng) {
        final int EARTH_RADIUS_KM = 6371;

        double latDistance = Math.toRadians(destLat - originLat);
        double lngDistance = Math.toRadians(destLng - originLng);

        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(originLat)) * Math.cos(Math.toRadians(destLat))
                * Math.sin(lngDistance / 2) * Math.sin(lngDistance / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        double distance = EARTH_RADIUS_KM * c;

        return Math.round(distance * 100.0) / 100.0;
    }

    private double getBaseFare(VehicleCategory category) {
        return switch (category) {
            case ECONOMY -> BASE_FARE_ECONOMY;
            case COMFORT -> BASE_FARE_COMFORT;
            case PREMIUM -> BASE_FARE_PREMIUM;
            case XL -> BASE_FARE_XL;
            case BIKE -> BASE_FARE_BIKE;
        };
    }

    private double getPerKmRate(VehicleCategory category) {
        return switch (category) {
            case ECONOMY -> PER_KM_ECONOMY;
            case COMFORT -> PER_KM_COMFORT;
            case PREMIUM -> PER_KM_PREMIUM;
            case XL -> PER_KM_XL;
            case BIKE -> PER_KM_BIKE;
        };
    }
}
