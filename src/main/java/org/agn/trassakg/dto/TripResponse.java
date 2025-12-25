package org.agn.trassakg.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.agn.trassakg.domain.TripStatus;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TripResponse {
    private Long id;
    private String driverName;
    private String fromLocation;
    private String toLocation;
    private LocalDateTime departureTime;
    private Double price;
    private Integer availableSeats;
    private String description;
    private TripStatus status;
}
