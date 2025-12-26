package org.agn.trassakg.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateVehicleRequest {

    @NotBlank(message = "Make is mandatory")
    private String make;

    @NotBlank(message = "Model is mandatory")
    private String model;

    @NotNull(message = "Year is mandatory")
    private int year;

    private String color;

    @NotBlank(message = "License plate is mandatory")
    @Size(min = 3, max = 10, message = "License plate must be between 3 and 10 characters")
    private String licensePlate;
}
