package org.agn.trassakg.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateBookingRequest {
    @NotNull(message = "Number of seats to book is mandatory")
    @Min(value = 1, message = "You must book at least 1 seat")
    private int seatsBooked;
}
