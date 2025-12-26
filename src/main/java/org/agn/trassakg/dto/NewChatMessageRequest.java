package org.agn.trassakg.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class NewChatMessageRequest {
    @NotNull(message = "Chat room ID is mandatory")
    private Long chatRoomId;

    @NotBlank(message = "Message content cannot be empty")
    private String content;
}
