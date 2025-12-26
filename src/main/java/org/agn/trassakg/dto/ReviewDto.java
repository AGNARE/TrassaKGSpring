package org.agn.trassakg.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ReviewDto {
    private Long id;
    private Long tripId;
    private Long authorId;
    private String authorName;
    private Long targetUserId;
    private String targetUserName;
    private int rating;
    private String comment;
    private LocalDateTime createdAt;
}
