package org.agn.trassakg.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.agn.trassakg.dto.ChatMessageDto;
import org.agn.trassakg.dto.NewChatMessageRequest;
import org.agn.trassakg.service.ChatService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

@Controller
@Slf4j
@RequiredArgsConstructor
public class WebSocketMessageController {

    private final ChatService chatService;

    @MessageMapping("/chat.sendMessage") // client sends messages to /app/chat.sendMessage
    public void sendMessage(@Payload NewChatMessageRequest chatMessage, Authentication authentication) {
        // Here, the authentication.getName() should return the username (email)
        ChatMessageDto savedMessage = chatService.saveChatMessage(chatMessage, authentication.getName());
        log.info("Message sent by {} in chat room {}: {}", authentication.getName(), savedMessage.getChatRoomId(), savedMessage.getContent());
    }
}
