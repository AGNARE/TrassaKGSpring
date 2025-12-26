package org.agn.trassakg.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VehicleDto {
    private Long id;
    private String make;
    private String model;
    private int year;
    private String color;
    private String licensePlate;
}
