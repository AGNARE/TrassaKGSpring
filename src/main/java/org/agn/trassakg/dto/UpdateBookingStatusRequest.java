package org.agn.trassakg.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.agn.trassakg.domain.BookingStatus;

@Data
public class UpdateBookingStatusRequest {
    @NotNull
    private BookingStatus status;
}
