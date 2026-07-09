package com.collabworks.service.websocket;

import com.collabworks.api.dto.message.MessageRequestDTO;
import com.collabworks.api.dto.message.MessageResponseDTO;
import com.collabworks.api.entity.User;
import com.collabworks.service.exception.ResourceNotFoundException;
import com.collabworks.service.repository.UserRepository;
import com.collabworks.service.service.MessageService;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import java.security.Principal;

@Controller
public class MessageWebSocketController {

    private final MessageService messageService;
    private final SimpMessagingTemplate messagingTemplate;
    private final UserRepository userRepository;

    public MessageWebSocketController(MessageService messageService,
                                      SimpMessagingTemplate messagingTemplate,
                                      UserRepository userRepository) {
        this.messageService = messageService;
        this.messagingTemplate = messagingTemplate;
        this.userRepository = userRepository;
    }

    // Client sends to: /app/private-message
//    @MessageMapping("/private-message")
//    public void handlePrivateMessage(@Payload MessageRequestDTO request, Principal principal) {
//        System.out.println("1. Controller entered");
//        User authenticatedUser = resolveAndVerifySender(principal, request.getSenderId());
//        System.out.println("2. Sender verified");
//        // Saved to MySQL here, BEFORE anything is broadcast
//        MessageResponseDTO saved = messageService.sendPrivateMessage(request);
//        System.out.println("3. Message saved");
//        User receiver = userRepository.findById(saved.getReceiverId())
//                .orElseThrow(() -> new ResourceNotFoundException("Receiver not found"));
//        System.out.println("4. Receiver found");
//        // Deliver to receiver's private queue (by EMAIL, since that's the Principal)
//        messagingTemplate.convertAndSendToUser(
//                receiver.getEmail(),
//                "/queue/messages",
//                saved
//        );
//        System.out.println("5. Sent to receiver");
//        // Echo back to sender's own private queue
//        messagingTemplate.convertAndSendToUser(
//                authenticatedUser.getEmail(),
//                "/queue/messages",
//                saved
//        );
//        System.out.println("6. Sent back to sender");
//    }


    @MessageMapping("/private-message")
    public void handlePrivateMessage(
            @Payload MessageRequestDTO request,
            Principal principal) {

        System.out.println("STEP 1");

        User authenticatedUser =
                resolveAndVerifySender(principal, request.getSenderId());

        System.out.println("STEP 2");

        System.out.println("Calling sendPrivateMessage()");

        MessageResponseDTO saved =
                messageService.sendPrivateMessage(request);

        System.out.println("Returned from sendPrivateMessage()");
        System.out.println("STEP 3");

        User receiver =
                userRepository.findById(saved.getReceiverId())
                        .orElseThrow();

        System.out.println("STEP 4");

        messagingTemplate.convertAndSendToUser(
                receiver.getEmail(),
                "/queue/messages",
                saved
        );

        System.out.println("STEP 5");

        messagingTemplate.convertAndSendToUser(
                authenticatedUser.getEmail(),
                "/queue/messages",
                saved
        );

        System.out.println("STEP 6");
    }

    // Client sends to: /app/project-message
    @MessageMapping("/project-message")
    public void handleProjectMessage(@Payload MessageRequestDTO request, Principal principal) {

        resolveAndVerifySender(principal, request.getSenderId());

        // Saved to MySQL here, BEFORE broadcast
        MessageResponseDTO saved = messageService.sendProjectMessage(request);

        messagingTemplate.convertAndSend(
                "/topic/project/" + saved.getProjectId(),
                saved
        );
    }

    /**
     * Confirms the WebSocket session's authenticated identity (from the JWT)
     * matches the senderId claimed in the payload. Blocks sender spoofing.
     */
    private User resolveAndVerifySender(Principal principal, Long claimedSenderId) {

        System.out.println("========== VERIFY ==========");

        System.out.println("Principal object = " + principal);

        if (principal != null) {
            System.out.println("Principal name = " + principal.getName());
        }

        System.out.println("Claimed senderId = " + claimedSenderId);

        if (principal == null) {
            System.out.println("FAILED -> principal is NULL");
            throw new AccessDeniedException("Unauthenticated WebSocket session");
        }

        User authenticatedUser =
                userRepository.findByEmail(principal.getName())
                        .orElseThrow(() -> {
                            System.out.println("FAILED -> User not found in DB");
                            return new ResourceNotFoundException("Authenticated user not found");
                        });

        System.out.println("Authenticated User Email = " + authenticatedUser.getEmail());

        System.out.println("Authenticated User ID = " + authenticatedUser.getId());

        if (!authenticatedUser.getId().equals(claimedSenderId)) {

            System.out.println("FAILED -> sender mismatch");

            throw new AccessDeniedException(
                    "senderId does not match authenticated user");
        }

        System.out.println("Sender Verified Successfully");

        return authenticatedUser;
    }

    /**
     * Sends a visible error back to the sender instead of failing silently.
     */
    @MessageExceptionHandler
    public void handleException(Exception ex, Principal principal) {
        if (principal != null) {
            messagingTemplate.convertAndSendToUser(
                    principal.getName(),
                    "/queue/errors",
                    ex.getMessage()
            );
        }
    }
}