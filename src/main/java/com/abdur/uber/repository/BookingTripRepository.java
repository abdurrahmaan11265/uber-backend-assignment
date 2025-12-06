package com.abdur.uber.repository;

import com.abdur.uber.entity.BookingTrip;
import com.abdur.uber.enums.TripStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingTripRepository extends MongoRepository<BookingTrip, String> {

    List<BookingTrip> findByRiderAccountId(String riderAccountId);

    List<BookingTrip> findByDriverAccountId(String driverAccountId);

    List<BookingTrip> findByTripStatus(TripStatus tripStatus);

    List<BookingTrip> findByRiderAccountIdAndTripStatus(String riderAccountId, TripStatus tripStatus);

    List<BookingTrip> findByDriverAccountIdAndTripStatus(String driverAccountId, TripStatus tripStatus);
}
