package org.agn.trassakg.dto;

import lombok.Data;
import org.agn.trassakg.domain.Role;

@Data
public class UpdateUserProfileRequest {
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String bio;
    private Role role; // To allow switching roles
}
