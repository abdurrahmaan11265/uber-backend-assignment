package com.abdur.uber.repository;

import com.abdur.uber.entity.DriverProfile;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverProfileRepository extends MongoRepository<DriverProfile, String> {

    Optional<DriverProfile> findByUserAccountId(String userAccountId);

    List<DriverProfile> findByAvailableTrue();

    List<DriverProfile> findByAverageRatingGreaterThanEqual(double minRating);
}
