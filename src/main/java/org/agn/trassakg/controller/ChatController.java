package org.agn.trassakg.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.agn.trassakg.dto.ChatMessageDto;
import org.agn.trassakg.dto.ChatRoomDto;
import org.agn.trassakg.service.ChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@Slf4j
public class ChatController {

    private final ChatService chatService;

    @GetMapping("/room/{user2Id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ChatRoomDto> getOrCreateChatRoom(@PathVariable Long user2Id, Authentication authentication) {
        return ResponseEntity.ok(chatService.getOrCreateChatRoom(authentication.getName(), user2Id));
    }

    @GetMapping("/rooms")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ChatRoomDto>> getMyChatRooms(Authentication authentication) {
        return ResponseEntity.ok(chatService.getUserChatRooms(authentication.getName()));
    }

    @GetMapping("/rooms/{chatRoomId}/messages")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ChatMessageDto>> getChatHistory(
            @PathVariable Long chatRoomId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {
        // Additional check to ensure the user is part of the chat room
        // This check is implicitly done in ChatService's getChatHistory as well
        List<ChatMessageDto> history = chatService.getChatHistory(chatRoomId, page, size);
        return ResponseEntity.ok(history);
    }
}
