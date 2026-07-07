package com.collabworks.service.controllerimpl;

import com.collabworks.api.controller.MessageController;
import com.collabworks.api.entity.Message;
import com.collabworks.service.service.impl.MessageServiceImpl;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class MessageControllerImpl implements MessageController {

    private final MessageServiceImpl messageService;

    public MessageControllerImpl(MessageServiceImpl messageService) {
        this.messageService = messageService;
    }

    // ================= PRIVATE CHAT =================

    @Override
    @PostMapping("/private")
    public Message sendPrivateMessage(@RequestBody Message message) {
        return messageService.sendPrivateMessage(message);
    }

    @Override
    @GetMapping("/private/{senderId}/{receiverId}")
    public List<Message> getPrivateConversation(
            @PathVariable("senderId") Long senderId,
            @PathVariable("receiverId") Long receiverId) {

        return messageService.getPrivateConversation(senderId, receiverId);
    }

    // ================= PROJECT CHAT =================

    @Override
    @PostMapping("/project")
    public Message sendProjectMessage(@RequestBody Message message) {
        return messageService.sendProjectMessage(message);
    }

    @Override
    @GetMapping("/project/{projectId}")
    public List<Message> getProjectMessages(
            @PathVariable("projectId") Long projectId) {

        return messageService.getProjectMessages(projectId);
    }
}