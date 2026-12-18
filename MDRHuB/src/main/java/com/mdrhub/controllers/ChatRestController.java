package com.mdrhub.controllers;

import java.security.Principal;
import java.util.List;

import com.mdrhub.dto.ChatMessageDto;
import com.mdrhub.services.ChatService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class ChatRestController {
    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatRestController(ChatService chatService, SimpMessagingTemplate messagingTemplate) {
        this.chatService = chatService;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/chat.send")
    public void sendMessage(ChatMessageDto request, Principal principal) {
        if (principal == null || request == null) return;
        try {
            ChatMessageDto saved = chatService.sendMessage(
                    principal.getName(), request.getReceiver(), request.getContent());
            messagingTemplate.convertAndSendToUser(saved.getReceiver(), "/queue/messages", saved);
            messagingTemplate.convertAndSendToUser(saved.getSender(), "/queue/messages", saved);
        } catch (IllegalArgumentException ignored) {
            // Invalid or unauthorized messages are rejected; never trust a client-supplied sender.
        }
    }

    @GetMapping("/api/chat/history/{username}")
    @ResponseBody
    public ResponseEntity<List<ChatMessageDto>> history(
            @PathVariable String username, HttpSession session) {
        Object loggedIn = session.getAttribute("username");
        if (loggedIn == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        return ResponseEntity.ok(chatService.getConversation(loggedIn.toString(), username));
    }
}
