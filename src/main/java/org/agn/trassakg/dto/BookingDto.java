package org.agn.trassakg.dto;

import lombok.Builder;
import lombok.Data;
import org.agn.trassakg.domain.BookingStatus;

import java.time.LocalDateTime;

@Data
@Builder
public class BookingDto {
    private Long id;
    private Long tripId;
    private Long passengerId;
    private String passengerName;
    private int seatsBooked;
    private BookingStatus status;
    private LocalDateTime createdAt;
}
