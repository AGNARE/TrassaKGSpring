package org.agn.trassakg.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateReviewRequest {
    
    @NotNull
    private Long tripId;

    @NotNull
    private Long targetUserId;

    @NotNull
    @Min(1)
    @Max(5)
    private int rating;

    private String comment;
}
