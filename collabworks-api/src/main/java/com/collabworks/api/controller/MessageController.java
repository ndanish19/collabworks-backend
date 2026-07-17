package com.collabworks.api.controller;

import com.collabworks.api.dto.message.ConversationUserDTO;
import com.collabworks.api.dto.message.MessageRequestDTO;
import com.collabworks.api.dto.message.MessageResponseDTO;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import java.security.Principal;
import java.util.List;

public interface MessageController {

    MessageResponseDTO sendPrivateMessage(@RequestBody MessageRequestDTO request);

    List<MessageResponseDTO> getPrivateConversation(
            @PathVariable("senderId") Long senderId,
            @PathVariable("receiverId") Long receiverId
    );

    MessageResponseDTO sendProjectMessage(@RequestBody MessageRequestDTO request);

    List<MessageResponseDTO> getProjectMessages(
            @PathVariable("projectId") Long projectId
    );

    List<ConversationUserDTO> getPrivateConversations(Principal principal);
}