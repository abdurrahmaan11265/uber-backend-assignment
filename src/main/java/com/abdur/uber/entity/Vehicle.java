package com.abdur.uber.entity;

import com.abdur.uber.enums.VehicleCategory;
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
@Document(collection = "vehicles")
public class Vehicle {

    @Id
    private String vehicleId;

    private String driverAccountId;

    private String licensePlate;

    private String manufacturer;

    private String modelName;

    private String colorCode;

    private int manufacturingYear;

    private VehicleCategory category;

    private int passengerCapacity;

    private boolean isVerified;
}
