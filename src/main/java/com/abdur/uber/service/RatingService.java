package com.abdur.uber.service;

import com.abdur.uber.entity.BookingTrip;
import com.abdur.uber.entity.DriverProfile;
import com.abdur.uber.entity.TripRating;
import com.abdur.uber.entity.UserAccount;
import com.abdur.uber.enums.TripStatus;
import com.abdur.uber.exception.DuplicateResourceException;
import com.abdur.uber.exception.InvalidOperationException;
import com.abdur.uber.exception.ResourceNotFoundException;
import com.abdur.uber.payload.RatingPayload;
import com.abdur.uber.repository.BookingTripRepository;
import com.abdur.uber.repository.DriverProfileRepository;
import com.abdur.uber.repository.TripRatingRepository;
import com.abdur.uber.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RatingService {

    private final TripRatingRepository tripRatingRepository;
    private final BookingTripRepository bookingTripRepository;
    private final UserAccountRepository userAccountRepository;
    private final DriverProfileRepository driverProfileRepository;

    @Transactional
    public TripRating submitRating(RatingPayload payload) {
        UserAccount rater = getCurrentUser();

        BookingTrip trip = bookingTripRepository.findById(payload.getTripId())
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found with id: " + payload.getTripId()));

        if (trip.getTripStatus() != TripStatus.FINISHED) {
            throw new InvalidOperationException("Can only rate completed trips");
        }

        boolean isRider = trip.getRiderAccountId().equals(rater.getAccountId());
        boolean isDriver = trip.getDriverAccountId() != null &&
                           trip.getDriverAccountId().equals(rater.getAccountId());

        if (!isRider && !isDriver) {
            throw new InvalidOperationException("You are not authorized to rate this trip");
        }

        String ratedAccountId = isRider ? trip.getDriverAccountId() : trip.getRiderAccountId();

        if (tripRatingRepository.findByTripIdAndRaterAccountId(payload.getTripId(), rater.getAccountId()).isPresent()) {
            throw new DuplicateResourceException("You have already rated this trip");
        }

        TripRating rating = TripRating.builder()
                .tripId(payload.getTripId())
                .raterAccountId(rater.getAccountId())
                .ratedAccountId(ratedAccountId)
                .starRating(payload.getStarRating())
                .feedbackComment(payload.getFeedbackComment())
                .submittedAt(LocalDateTime.now())
                .build();

        TripRating savedRating = tripRatingRepository.save(rating);

        if (isRider && trip.getDriverAccountId() != null) {
            updateDriverAverageRating(trip.getDriverAccountId());
        }

        return savedRating;
    }

    public List<TripRating> getRatingsForAccount(String accountId) {
        return tripRatingRepository.findByRatedAccountId(accountId);
    }

    public double getAverageRatingForAccount(String accountId) {
        List<TripRating> ratings = tripRatingRepository.findByRatedAccountId(accountId);

        if (ratings.isEmpty()) {
            return 0.0;
        }

        double totalStars = ratings.stream()
                .mapToInt(TripRating::getStarRating)
                .sum();

        return Math.round((totalStars / ratings.size()) * 100.0) / 100.0;
    }

    private void updateDriverAverageRating(String driverAccountId) {
        DriverProfile driverProfile = driverProfileRepository.findByUserAccountId(driverAccountId)
                .orElse(null);

        if (driverProfile != null) {
            double averageRating = getAverageRatingForAccount(driverAccountId);
            driverProfile.setAverageRating(averageRating);
            driverProfileRepository.save(driverProfile);
        }
    }

    private UserAccount getCurrentUser() {
        String emailAddress = SecurityContextHolder.getContext().getAuthentication().getName();
        return userAccountRepository.findByEmailAddress(emailAddress)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found"));
    }
}
