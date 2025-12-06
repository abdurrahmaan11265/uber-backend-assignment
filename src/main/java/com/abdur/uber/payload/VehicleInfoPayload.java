package com.abdur.uber.payload;

import com.abdur.uber.enums.VehicleCategory;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleInfoPayload {

    private String licensePlate;

    private String manufacturer;

    private String modelName;

    private String colorCode;

    private VehicleCategory category;
}
