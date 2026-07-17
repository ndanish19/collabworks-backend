package com.collabworks.service.service;

import com.collabworks.api.dto.message.ConversationUserDTO;
import com.collabworks.api.dto.message.MessageRequestDTO;
import com.collabworks.api.dto.message.MessageResponseDTO;

import java.util.List;

public interface MessageService {

    // Send a private message
    MessageResponseDTO sendPrivateMessage(MessageRequestDTO request);

    // Send a project message
    MessageResponseDTO sendProjectMessage(MessageRequestDTO request);

    // Get conversation between two users
    List<MessageResponseDTO> getPrivateConversation(Long senderId, Long receiverId);

    // Get all messages of a project
    List<MessageResponseDTO> getProjectMessages(Long projectId);

    List<ConversationUserDTO> getPrivateConversations(String authenticatedEmail);
}