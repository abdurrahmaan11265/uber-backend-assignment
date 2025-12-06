package com.abdur.uber.payload;

import com.abdur.uber.enums.VehicleCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingPayload {

    @NotBlank(message = "Origin address is mandatory")
    private String originAddress;

    @NotNull(message = "Origin latitude is mandatory")
    private Double originLatitude;

    @NotNull(message = "Origin longitude is mandatory")
    private Double originLongitude;

    @NotBlank(message = "Destination address is mandatory")
    private String destinationAddress;

    @NotNull(message = "Destination latitude is mandatory")
    private Double destinationLatitude;

    @NotNull(message = "Destination longitude is mandatory")
    private Double destinationLongitude;

    private VehicleCategory preferredCategory;
}
