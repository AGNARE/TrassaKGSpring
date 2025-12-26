package org.agn.trassakg.dto;

import lombok.Builder;
import lombok.Data;
import org.agn.trassakg.domain.Role;

import java.util.List;

@Data
@Builder
public class UserProfileDto {
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private Role currentRole;
    private String bio;
    private Double driverRating;
    private Double passengerRating;
    private List<VehicleDto> vehicles;
}
