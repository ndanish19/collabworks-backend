package com.collabworks.service.controllerimpl;

import com.collabworks.api.controller.MessageController;
import com.collabworks.api.dto.message.ConversationUserDTO;
import com.collabworks.api.dto.message.MessageRequestDTO;
import com.collabworks.api.dto.message.MessageResponseDTO;
import com.collabworks.service.service.MessageService;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class MessageControllerImpl implements MessageController {

    private final MessageService messageService;

    public MessageControllerImpl(MessageService messageService) {
        this.messageService = messageService;
    }

    @Override
    @PostMapping("/private")
    public MessageResponseDTO sendPrivateMessage(@RequestBody MessageRequestDTO request) {
        return messageService.sendPrivateMessage(request);
    }

    @Override
    @GetMapping("/private/{senderId}/{receiverId}")
    public List<MessageResponseDTO> getPrivateConversation(
            @PathVariable("senderId") Long senderId,
            @PathVariable("receiverId") Long receiverId) {
        return messageService.getPrivateConversation(senderId, receiverId);
    }

    @Override
    @PostMapping("/project")
    public MessageResponseDTO sendProjectMessage(@RequestBody MessageRequestDTO request) {
        return messageService.sendProjectMessage(request);
    }

    @Override
    @GetMapping("/project/{projectId}")
    public List<MessageResponseDTO> getProjectMessages(
            @PathVariable("projectId") Long projectId) {
        return messageService.getProjectMessages(projectId);
    }
    @Override
    @GetMapping("/private-conversations")
    public List<ConversationUserDTO> getPrivateConversations(Principal principal) {
        return messageService.getPrivateConversations(principal.getName());
    }
}