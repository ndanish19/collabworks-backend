package com.collabworks.service.service.impl;

import com.collabworks.api.entity.Message;
import com.collabworks.api.entity.Project;
import com.collabworks.api.entity.User;
import com.collabworks.api.enums.MessageType;
import com.collabworks.service.exception.ResourceNotFoundException;
import com.collabworks.service.repository.MessageRepository;
import com.collabworks.service.repository.ProjectRepository;
import com.collabworks.service.repository.UserRepository;
import com.collabworks.service.service.MessageService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MessageServiceImpl implements MessageService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;

    public MessageServiceImpl(MessageRepository messageRepository,
                              UserRepository userRepository,
                              ProjectRepository projectRepository) {

        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
    }

    @Override
    public Message sendPrivateMessage(Message message) {

        User sender = userRepository.findById(message.getSender().getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Sender not found"));

        User receiver = userRepository.findById(message.getReceiver().getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Receiver not found"));

        message.setSender(sender);
        message.setReceiver(receiver);
        message.setProject(null);

        message.setMessageType(MessageType.PRIVATE);
        message.setSentAt(LocalDateTime.now());

        return messageRepository.save(message);
    }

    @Override
    public Message sendProjectMessage(Message message) {

        User sender = userRepository.findById(message.getSender().getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Sender not found"));

        Project project = projectRepository.findById(message.getProject().getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project not found"));

        message.setSender(sender);
        message.setProject(project);
        message.setReceiver(null);

        message.setMessageType(MessageType.PROJECT);
        message.setSentAt(LocalDateTime.now());

        return messageRepository.save(message);
    }

    @Override
    public List<Message> getPrivateConversation(Long senderId, Long receiverId) {

        User sender = userRepository.findById(senderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Sender not found"));

        User receiver = userRepository.findById(receiverId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Receiver not found"));

        return messageRepository
                .findBySenderAndReceiverOrSenderAndReceiverOrderBySentAtAsc(
                        sender,
                        receiver,
                        receiver,
                        sender
                );
    }

    @Override
    public List<Message> getProjectMessages(Long projectId) {

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project not found"));

        return messageRepository.findByProjectOrderBySentAtAsc(project);
    }
}