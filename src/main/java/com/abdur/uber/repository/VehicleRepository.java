package com.abdur.uber.repository;

import com.abdur.uber.entity.Vehicle;
import com.abdur.uber.enums.VehicleCategory;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends MongoRepository<Vehicle, String> {

    Optional<Vehicle> findByDriverAccountId(String driverAccountId);

    List<Vehicle> findByCategory(VehicleCategory category);

    Optional<Vehicle> findByLicensePlate(String licensePlate);

    List<Vehicle> findByIsVerifiedTrue();
}
