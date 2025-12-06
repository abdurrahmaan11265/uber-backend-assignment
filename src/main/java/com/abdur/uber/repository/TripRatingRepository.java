package com.abdur.uber.repository;

import com.abdur.uber.entity.TripRating;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TripRatingRepository extends MongoRepository<TripRating, String> {

    Optional<TripRating> findByTripIdAndRaterAccountId(String tripId, String raterAccountId);

    List<TripRating> findByRatedAccountId(String ratedAccountId);

    List<TripRating> findByTripId(String tripId);
}
