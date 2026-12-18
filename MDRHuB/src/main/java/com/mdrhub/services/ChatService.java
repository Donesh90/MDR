package com.mdrhub.services;

import java.util.List;
import com.mdrhub.dto.ChatMessageDto;

public interface ChatService {
    ChatMessageDto sendMessage(String sender, String receiver, String content);
    List<ChatMessageDto> getConversation(String username, String otherUsername);
}
