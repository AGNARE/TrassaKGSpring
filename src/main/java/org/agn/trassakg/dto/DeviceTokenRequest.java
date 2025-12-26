package org.agn.trassakg.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DeviceTokenRequest {
    @NotBlank(message = "FCM token is mandatory")
    private String token;
}
