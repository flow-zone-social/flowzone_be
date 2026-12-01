package com.flowzone.chat.internal.service;

import com.flowzone.chat.internal.dto.*;

import java.util.List;
import java.util.Map;
import com.flowzone.chat.internal.dto.ConversationDTO;
import com.flowzone.chat.internal.dto.CreateConversationRequest;
import com.flowzone.chat.internal.dto.MarkReadDTO;
import com.flowzone.chat.internal.dto.MessageDTO;
import com.flowzone.chat.internal.dto.SendMessageRequest;

public interface ChatService {

    List<ConversationDTO> getConversationsForUser(String userId);

    ConversationDTO createConversation(String userId, CreateConversationRequest request);

    List<MessageDTO> getMessages(String conversationId, String userId, String cursor);

    MessageDTO sendMessage(String userId, SendMessageRequest request);

    List<String> getMemberIds(String conversationId);

    void markReadConversation(MarkReadDTO request, String userId);

    Map<String, Boolean> listConversationOnline(List<String> userId);
}
