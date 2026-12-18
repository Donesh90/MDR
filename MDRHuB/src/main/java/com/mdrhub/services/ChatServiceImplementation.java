package com.mdrhub.services;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mdrhub.dto.ChatMessageDto;
import com.mdrhub.entities.ChatMessage;
import com.mdrhub.entities.User;
import com.mdrhub.repositories.ChatMessageRepository;
import com.mdrhub.repositories.UserRepository;

@Service
public class ChatServiceImplementation implements ChatService {
    private final ChatMessageRepository messages;
    private final UserRepository users;

    public ChatServiceImplementation(ChatMessageRepository messages, UserRepository users) {
        this.messages = messages;
        this.users = users;
    }

    @Override
    @Transactional
    public ChatMessageDto sendMessage(String senderName, String receiverName, String content) {
        if (senderName == null || receiverName == null || senderName.equals(receiverName)
                || content == null || content.isBlank() || content.length() > 4000) {
            throw new IllegalArgumentException("Invalid chat message.");
        }
        User sender = users.findByUsername(senderName);
        User receiver = users.findByUsername(receiverName);
        if (sender == null || receiver == null) throw new IllegalArgumentException("User not found.");

        ChatMessage entity = new ChatMessage();
        entity.setSender(sender);
        entity.setRecipient(receiver);
        entity.setContent(content.trim());
        ChatMessage saved = messages.save(entity);

        ChatMessageDto dto = new ChatMessageDto();
        dto.setSender(senderName);
        dto.setReceiver(receiverName);
        dto.setContent(saved.getContent());
        dto.setSentAt(saved.getSentAt());
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatMessageDto> getConversation(String username, String otherUsername) {
        User a = users.findByUsername(username);
        User b = users.findByUsername(otherUsername);
        if (a == null || b == null || Objects.equals(a.getId(), b.getId())) return List.of();
        return messages.conversation(a, b).stream().map(m -> {
            ChatMessageDto dto = new ChatMessageDto();
            dto.setSender(m.getSender().getUsername());
            dto.setReceiver(m.getRecipient().getUsername());
            dto.setContent(m.getContent());
            dto.setSentAt(m.getSentAt());
            return dto;
        }).collect(Collectors.toList());
    }
}
