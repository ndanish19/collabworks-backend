package com.collabworks.service.service.impl;

import com.collabworks.api.dto.message.ConversationUserDTO;
import com.collabworks.api.dto.message.MessageRequestDTO;
import com.collabworks.api.dto.message.MessageResponseDTO;
import com.collabworks.api.entity.Message;
import com.collabworks.api.entity.Project;
import com.collabworks.api.entity.User;
import com.collabworks.api.enums.MessageType;
import com.collabworks.service.exception.ResourceNotFoundException;
import com.collabworks.service.repository.MessageRepository;
import com.collabworks.service.repository.ProjectRepository;
import com.collabworks.service.repository.UserRepository;
import com.collabworks.service.service.MessageService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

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

//    @Override
//    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','TEAM_LEAD','EMPLOYEE','CLIENT')")
//    public MessageResponseDTO sendPrivateMessage(MessageRequestDTO request) {
//
//        User sender = userRepository.findById(request.getSenderId())
//                .orElseThrow(() -> new ResourceNotFoundException("Sender not found"));
//
//        User receiver = userRepository.findById(request.getReceiverId())
//                .orElseThrow(() -> new ResourceNotFoundException("Receiver not found"));
//
//        Message message = new Message();
//        message.setContent(request.getContent());
//        message.setSender(sender);
//        message.setReceiver(receiver);
//        message.setProject(null);
//        message.setMessageType(MessageType.PRIVATE);
//        message.setSentAt(LocalDateTime.now());
//
//        Message saved = messageRepository.save(message);
//        return toResponseDTO(saved);
//    }

    @Override
//    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','TEAM_LEAD','EMPLOYEE','CLIENT')")
    public MessageResponseDTO sendPrivateMessage(MessageRequestDTO request) {

        System.out.println("===== MESSAGE SERVICE =====");

        System.out.println("A. Request received");
        System.out.println(request);

        User sender = userRepository.findById(request.getSenderId())
                .orElseThrow(() -> new ResourceNotFoundException("Sender not found"));

        System.out.println("B. Sender found -> " + sender.getId() + " : " + sender.getEmail());

        User receiver = userRepository.findById(request.getReceiverId())
                .orElseThrow(() -> new ResourceNotFoundException("Receiver not found"));

        System.out.println("C. Receiver found -> " + receiver.getId() + " : " + receiver.getEmail());

        Message message = new Message();

        message.setContent(request.getContent());
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setProject(null);
        message.setMessageType(MessageType.PRIVATE);
        message.setSentAt(LocalDateTime.now());

        System.out.println("D. Message object created");

        Message saved = messageRepository.save(message);

        System.out.println("E. Message saved with id = " + saved.getId());

        MessageResponseDTO dto = toResponseDTO(saved);

        System.out.println("F. DTO created");
        System.out.println("===== END MESSAGE SERVICE =====");

        return dto;
    }

    @Override
//    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','TEAM_LEAD','EMPLOYEE','CLIENT')")
    public MessageResponseDTO sendProjectMessage(MessageRequestDTO request) {

        User sender = userRepository.findById(request.getSenderId())
                .orElseThrow(() -> new ResourceNotFoundException("Sender not found"));

        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        Message message = new Message();
        message.setContent(request.getContent());
        message.setSender(sender);
        message.setReceiver(null);
        message.setProject(project);
        message.setMessageType(MessageType.PROJECT);
        message.setSentAt(LocalDateTime.now());

        Message saved = messageRepository.save(message);
        return toResponseDTO(saved);
    }


    @Override
//    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','TEAM_LEAD','EMPLOYEE','CLIENT')")
    public List<MessageResponseDTO> getPrivateConversation(Long senderId, Long receiverId) {

        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new ResourceNotFoundException("Sender not found"));

        User receiver = userRepository.findById(receiverId)
                .orElseThrow(() -> new ResourceNotFoundException("Receiver not found"));

        return messageRepository
                .findBySenderAndReceiverOrSenderAndReceiverOrderBySentAtAsc(
                        sender, receiver, receiver, sender)
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
//    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','TEAM_LEAD','EMPLOYEE','CLIENT')")
    public List<MessageResponseDTO> getProjectMessages(Long projectId) {

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        return messageRepository.findByProjectOrderBySentAtAsc(project)
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    // ================= MAPPER =================

    private MessageResponseDTO toResponseDTO(Message message) {
        MessageResponseDTO dto = new MessageResponseDTO();
        dto.setId(message.getId());
        dto.setContent(message.getContent());
        dto.setSentAt(message.getSentAt());
        dto.setMessageType(message.getMessageType());

        dto.setSenderId(message.getSender().getId());
        dto.setSenderName(message.getSender().getName()); // adjust if getter differs

        if (message.getReceiver() != null) {
            dto.setReceiverId(message.getReceiver().getId());
            dto.setReceiverName(message.getReceiver().getName());
        }

        if (message.getProject() != null) {
            dto.setProjectId(message.getProject().getId());
            dto.setProjectName(message.getProject().getProjectName());
        }

        return dto;
    }
    @Override
    public List<ConversationUserDTO> getPrivateConversations(String authenticatedEmail) {

        User currentUser = userRepository.findByEmail(authenticatedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));

        List<User> asSender = messageRepository.findReceiversByCurrentUserAsSender(currentUser);
        List<User> asReceiver = messageRepository.findSendersByCurrentUserAsReceiver(currentUser);

        java.util.Map<Long, User> merged = new java.util.LinkedHashMap<>();
        for (User u : asSender) merged.put(u.getId(), u);
        for (User u : asReceiver) merged.put(u.getId(), u);

        return merged.values().stream()
                .map(u -> new ConversationUserDTO(
                        u.getId(),
                        u.getName(),
                        u.getRole() != null ? u.getRole().getRoleName() : null
                ))
                .collect(Collectors.toList());
    }
}