package org.agn.trassakg.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.agn.trassakg.domain.ChatMessage;
import org.agn.trassakg.domain.ChatRoom;
import org.agn.trassakg.domain.User;
import org.agn.trassakg.dto.ChatMessageDto;
import org.agn.trassakg.dto.ChatRoomDto;
import org.agn.trassakg.dto.NewChatMessageRequest;
import org.agn.trassakg.exception.ReviewException; // Reusing ReviewException for general chat errors for now
import org.agn.trassakg.repository.ChatMessageRepository;
import org.agn.trassakg.repository.ChatRoomRepository;
import org.agn.trassakg.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class ChatService {

    private final ChatRoomRepository chatRoomRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate; // To send messages to specific users/topics

    @Transactional
    public ChatRoomDto getOrCreateChatRoom(String user1Username, Long user2Id) {
        User user1 = findUserByUsername(user1Username);
        User user2 = findUserById(user2Id);

        return chatRoomRepository.findByUserIds(user1.getId(), user2.getId())
                .map(this::toDto)
                .orElseGet(() -> {
                    ChatRoom newChatRoom = ChatRoom.builder()
                            .user1(user1)
                            .user2(user2)
                            .build();
                    log.info("Creating new chat room between {} and {}", user1Username, user2.getEmail());
                    return toDto(chatRoomRepository.save(newChatRoom));
                });
    }

    @Transactional
    public ChatMessageDto saveChatMessage(NewChatMessageRequest request, String senderUsername) {
        User sender = findUserByUsername(senderUsername);
        ChatRoom chatRoom = chatRoomRepository.findById(request.getChatRoomId())
                .orElseThrow(() -> new ReviewException("ChatRoom not found with ID: " + request.getChatRoomId())); // Reusing ReviewException

        if (!chatRoom.getUser1().getId().equals(sender.getId()) && !chatRoom.getUser2().getId().equals(sender.getId())) {
            throw new ReviewException("Sender is not a participant of this chat room.");
        }

        ChatMessage chatMessage = ChatMessage.builder()
                .chatRoom(chatRoom)
                .sender(sender)
                .content(request.getContent())
                .build();
        
        ChatMessage savedMessage = chatMessageRepository.save(chatMessage);
        
        // Notify both participants
        String user1Destination = "/user/" + chatRoom.getUser1().getEmail() + "/queue/messages";
        String user2Destination = "/user/" + chatRoom.getUser2().getEmail() + "/queue/messages";

        ChatMessageDto messageDto = toDto(savedMessage);
        
        messagingTemplate.convertAndSend(user1Destination, messageDto);
        messagingTemplate.convertAndSend(user2Destination, messageDto);
        log.info("Message sent in chat room {} by {} to participants", chatRoom.getId(), senderUsername);
        
        return messageDto;
    }
    
    @Transactional(readOnly = true)
    public List<ChatMessageDto> getChatHistory(Long chatRoomId, int page, int size) {
        // Fetch in descending order of creation time, then reverse for chronological display
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return chatMessageRepository.findByChatRoomIdOrderByCreatedAtDesc(chatRoomId, pageable)
                .stream()
                .map(this::toDto)
                .sorted(Comparator.comparing(ChatMessageDto::getCreatedAt)) // Sort ascending for chronological display
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ChatRoomDto> getUserChatRooms(String username) {
        User user = findUserByUsername(username);
        return chatRoomRepository.findByUserParticipation(user.getId()).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
    
    private User findUserByUsername(String username) {
        return userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    private User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with ID: " + userId));
    }

    private ChatRoomDto toDto(ChatRoom chatRoom) {
        return ChatRoomDto.builder()
                .id(chatRoom.getId())
                .user1Id(chatRoom.getUser1().getId())
                .user1Name(chatRoom.getUser1().getFirstName() + " " + chatRoom.getUser1().getLastName())
                .user2Id(chatRoom.getUser2().getId())
                .user2Name(chatRoom.getUser2().getFirstName() + " " + chatRoom.getUser2().getLastName())
                .createdAt(chatRoom.getCreatedAt())
                .updatedAt(chatRoom.getUpdatedAt())
                .build();
    }

    private ChatMessageDto toDto(ChatMessage chatMessage) {
        return ChatMessageDto.builder()
                .id(chatMessage.getId())
                .chatRoomId(chatMessage.getChatRoom().getId())
                .senderId(chatMessage.getSender().getId())
                .senderName(chatMessage.getSender().getFirstName() + " " + chatMessage.getSender().getLastName())
                .content(chatMessage.getContent())
                .createdAt(chatMessage.getCreatedAt())
                .build();
    }
}
