package com.collabworks.service.security;

import org.springframework.lang.NonNull;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.messaging.support.MessageHeaderAccessor;

/**
 * Authenticates every WebSocket session at the moment of STOMP CONNECT.
 *
 * The JWT must be sent as a native STOMP header on the CONNECT frame:
 *   Authorization: Bearer <token>
 *
 * Browsers cannot attach custom headers to a raw WebSocket/SockJS handshake,
 * so the token travels inside the STOMP frame instead of an HTTP header.
 *
 * If the token is missing or invalid, the CONNECT is rejected and the
 * connection is closed before any subscription or message can happen.
 *
 * If valid, the resulting Authentication (email-based, from JwtService)
 * is attached to the STOMP session as its Principal. Every subsequent
 * @MessageMapping method and convertAndSendToUser(...) call uses this
 * Principal automatically.
 */
@Component
public class JwtChannelInterceptor implements ChannelInterceptor {

    private final JwtService jwtService;

    public JwtChannelInterceptor(JwtService jwtService) {
        this.jwtService = jwtService;
    }

//    @Override
//    public Message<?> preSend(@NonNull Message<?> message, @NonNull MessageChannel channel) {
//
//        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);
//
//        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
//
//            String authHeader = accessor.getFirstNativeHeader("Authorization");
//
//            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
//                throw new IllegalArgumentException(
//                        "Missing or malformed Authorization header on WebSocket CONNECT");
//            }
//
//            String token = authHeader.substring(7);
//
//            if (!jwtService.validateToken(token)) {
//                throw new IllegalArgumentException("Invalid or expired JWT on WebSocket CONNECT");
//            }
//
//            Authentication authentication = jwtService.getAuthentication(token);
//            accessor.setUser(authentication);
//            System.out.println("CONNECT COMMAND");
//            System.out.println("Authentication = " + authentication);
//            System.out.println("Accessor User = " + accessor.getUser());
//            System.out.println("Session Id = " + accessor.getSessionId());
//        }
//
//        return message;
//    }

//@Override
//public Message<?> preSend(Message<?> message, MessageChannel channel) {
//
//    StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);
//
//    System.out.println("--------------------------------");
//    System.out.println("COMMAND = " + accessor.getCommand());
//    System.out.println("SESSION = " + accessor.getSessionId());
//    System.out.println("USER = " + accessor.getUser());
//
//    if (StompCommand.CONNECT.equals(accessor.getCommand())) {
//
//        String authHeader = accessor.getFirstNativeHeader("Authorization");
//
//        String token = authHeader.substring(7);
//
//        Authentication authentication = jwtService.getAuthentication(token);
//
//        accessor.setUser(authentication);
//
//        System.out.println("AFTER SET USER = " + accessor.getUser());
//    }
//
//    return message;
//}


    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {

        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor == null) {
            return message;
        }

        System.out.println("--------------------------------");
        System.out.println("COMMAND = " + accessor.getCommand());
        System.out.println("SESSION = " + accessor.getSessionId());
        System.out.println("USER BEFORE = " + accessor.getUser());

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {

            String authHeader = accessor.getFirstNativeHeader("Authorization");

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new IllegalArgumentException("Missing Authorization header");
            }

            String token = authHeader.substring(7);

            Authentication authentication = jwtService.getAuthentication(token);

            accessor.setUser(authentication);

            System.out.println("USER AFTER = " + accessor.getUser());
        }

        return message;
    }
}