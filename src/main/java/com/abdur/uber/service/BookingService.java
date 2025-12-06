package com.abdur.uber.service;

import com.abdur.uber.entity.BookingTrip;
import com.abdur.uber.entity.DriverProfile;
import com.abdur.uber.entity.UserAccount;
import com.abdur.uber.entity.Vehicle;
import com.abdur.uber.enums.TripStatus;
import com.abdur.uber.enums.VehicleCategory;
import com.abdur.uber.exception.ResourceNotFoundException;
import com.abdur.uber.exception.InvalidOperationException;
import com.abdur.uber.payload.BookingPayload;
import com.abdur.uber.payload.DriverInfoPayload;
import com.abdur.uber.payload.TripResponsePayload;
import com.abdur.uber.payload.VehicleInfoPayload;
import com.abdur.uber.repository.BookingTripRepository;
import com.abdur.uber.repository.DriverProfileRepository;
import com.abdur.uber.repository.UserAccountRepository;
import com.abdur.uber.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingTripRepository bookingTripRepository;
    private final UserAccountRepository userAccountRepository;
    private final DriverProfileRepository driverProfileRepository;
    private final VehicleRepository vehicleRepository;
    private final FareCalculatorService fareCalculatorService;

    @Transactional
    public TripResponsePayload createBooking(BookingPayload payload) {
        UserAccount rider = getCurrentUser();

        VehicleCategory category = payload.getPreferredCategory() != null
                ? payload.getPreferredCategory()
                : VehicleCategory.ECONOMY;

        double distanceKm = fareCalculatorService.calculateDistanceKm(
                payload.getOriginLatitude(),
                payload.getOriginLongitude(),
                payload.getDestinationLatitude(),
                payload.getDestinationLongitude()
        );

        double estimatedFare = fareCalculatorService.calculateEstimatedFare(distanceKm, category);

        BookingTrip booking = BookingTrip.builder()
                .riderAccountId(rider.getAccountId())
                .originAddress(payload.getOriginAddress())
                .originLatitude(payload.getOriginLatitude())
                .originLongitude(payload.getOriginLongitude())
                .destinationAddress(payload.getDestinationAddress())
                .destinationLatitude(payload.getDestinationLatitude())
                .destinationLongitude(payload.getDestinationLongitude())
                .requestedCategory(category)
                .tripStatus(TripStatus.PENDING)
                .estimatedDistanceKm(distanceKm)
                .estimatedFare(estimatedFare)
                .requestedAt(LocalDateTime.now())
                .build();

        BookingTrip savedBooking = bookingTripRepository.save(booking);

        return mapToResponsePayload(savedBooking);
    }

    public List<TripResponsePayload> getAvailableTrips() {
        List<BookingTrip> pendingTrips = bookingTripRepository.findByTripStatus(TripStatus.PENDING);
        return pendingTrips.stream()
                .map(this::mapToResponsePayload)
                .collect(Collectors.toList());
    }

    @Transactional
    public TripResponsePayload acceptTrip(String tripId) {
        UserAccount driver = getCurrentUser();

        BookingTrip booking = bookingTripRepository.findById(tripId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found with id: " + tripId));

        if (booking.getTripStatus() != TripStatus.PENDING) {
            throw new InvalidOperationException("Trip is no longer available for acceptance");
        }

        DriverProfile driverProfile = driverProfileRepository.findByUserAccountId(driver.getAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found"));

        Vehicle vehicle = vehicleRepository.findByDriverAccountId(driver.getAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("No vehicle registered for driver"));

        booking.setDriverAccountId(driver.getAccountId());
        booking.setVehicleId(vehicle.getVehicleId());
        booking.setTripStatus(TripStatus.CONFIRMED);
        booking.setConfirmedAt(LocalDateTime.now());

        driverProfile.setAvailable(false);
        driverProfileRepository.save(driverProfile);

        BookingTrip updatedBooking = bookingTripRepository.save(booking);

        return mapToResponsePayload(updatedBooking);
    }

    @Transactional
    public TripResponsePayload startTrip(String tripId) {
        BookingTrip booking = bookingTripRepository.findById(tripId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found with id: " + tripId));

        if (booking.getTripStatus() != TripStatus.CONFIRMED) {
            throw new InvalidOperationException("Trip must be confirmed before starting");
        }

        booking.setTripStatus(TripStatus.IN_PROGRESS);
        booking.setStartedAt(LocalDateTime.now());

        BookingTrip updatedBooking = bookingTripRepository.save(booking);

        return mapToResponsePayload(updatedBooking);
    }

    @Transactional
    public TripResponsePayload completeTrip(String tripId) {
        BookingTrip booking = bookingTripRepository.findById(tripId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found with id: " + tripId));

        if (booking.getTripStatus() != TripStatus.IN_PROGRESS) {
            throw new InvalidOperationException("Trip must be in progress to complete");
        }

        booking.setTripStatus(TripStatus.FINISHED);
        booking.setCompletedAt(LocalDateTime.now());
        booking.setFinalFare(booking.getEstimatedFare());

        DriverProfile driverProfile = driverProfileRepository.findByUserAccountId(booking.getDriverAccountId())
                .orElse(null);

        if (driverProfile != null) {
            driverProfile.setAvailable(true);
            driverProfile.setTotalTripsCompleted(driverProfile.getTotalTripsCompleted() + 1);
            driverProfile.setTotalEarnings(driverProfile.getTotalEarnings() + booking.getFinalFare());
            driverProfileRepository.save(driverProfile);
        }

        BookingTrip updatedBooking = bookingTripRepository.save(booking);

        return mapToResponsePayload(updatedBooking);
    }

    @Transactional
    public TripResponsePayload cancelTrip(String tripId) {
        UserAccount currentUser = getCurrentUser();

        BookingTrip booking = bookingTripRepository.findById(tripId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found with id: " + tripId));

        if (booking.getTripStatus() == TripStatus.FINISHED ||
            booking.getTripStatus() == TripStatus.CANCELLED) {
            throw new InvalidOperationException("Cannot cancel a completed or already cancelled trip");
        }

        if (booking.getDriverAccountId() != null) {
            DriverProfile driverProfile = driverProfileRepository
                    .findByUserAccountId(booking.getDriverAccountId())
                    .orElse(null);

            if (driverProfile != null) {
                driverProfile.setAvailable(true);
                driverProfileRepository.save(driverProfile);
            }
        }

        booking.setTripStatus(TripStatus.CANCELLED);

        BookingTrip updatedBooking = bookingTripRepository.save(booking);

        return mapToResponsePayload(updatedBooking);
    }

    public List<TripResponsePayload> getRiderTrips() {
        UserAccount rider = getCurrentUser();
        List<BookingTrip> trips = bookingTripRepository.findByRiderAccountId(rider.getAccountId());
        return trips.stream()
                .map(this::mapToResponsePayload)
                .collect(Collectors.toList());
    }

    public List<TripResponsePayload> getDriverTrips() {
        UserAccount driver = getCurrentUser();
        List<BookingTrip> trips = bookingTripRepository.findByDriverAccountId(driver.getAccountId());
        return trips.stream()
                .map(this::mapToResponsePayload)
                .collect(Collectors.toList());
    }

    private UserAccount getCurrentUser() {
        String emailAddress = SecurityContextHolder.getContext().getAuthentication().getName();
        return userAccountRepository.findByEmailAddress(emailAddress)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found"));
    }

    private TripResponsePayload mapToResponsePayload(BookingTrip booking) {
        TripResponsePayload.TripResponsePayloadBuilder builder = TripResponsePayload.builder()
                .tripId(booking.getTripId())
                .riderAccountId(booking.getRiderAccountId())
                .driverAccountId(booking.getDriverAccountId())
                .originAddress(booking.getOriginAddress())
                .destinationAddress(booking.getDestinationAddress())
                .tripStatus(booking.getTripStatus())
                .vehicleCategory(booking.getRequestedCategory())
                .estimatedDistanceKm(booking.getEstimatedDistanceKm())
                .estimatedFare(booking.getEstimatedFare())
                .finalFare(booking.getFinalFare())
                .requestedAt(booking.getRequestedAt())
                .completedAt(booking.getCompletedAt());

        if (booking.getDriverAccountId() != null) {
            driverProfileRepository.findByUserAccountId(booking.getDriverAccountId())
                    .ifPresent(profile -> {
                        userAccountRepository.findById(booking.getDriverAccountId())
                                .ifPresent(account -> {
                                    builder.driverInfo(DriverInfoPayload.builder()
                                            .driverName(account.getFullName())
                                            .phoneNumber(account.getPhoneNumber())
                                            .averageRating(profile.getAverageRating())
                                            .totalTrips(profile.getTotalTripsCompleted())
                                            .currentLatitude(profile.getCurrentLatitude())
                                            .currentLongitude(profile.getCurrentLongitude())
                                            .build());
                                });
                    });

            vehicleRepository.findByDriverAccountId(booking.getDriverAccountId())
                    .ifPresent(vehicle -> {
                        builder.vehicleInfo(VehicleInfoPayload.builder()
                                .licensePlate(vehicle.getLicensePlate())
                                .manufacturer(vehicle.getManufacturer())
                                .modelName(vehicle.getModelName())
                                .colorCode(vehicle.getColorCode())
                                .category(vehicle.getCategory())
                                .build());
                    });
        }

        return builder.build();
    }
}
