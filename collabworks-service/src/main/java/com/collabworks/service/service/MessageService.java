package com.collabworks.service.service;

import com.collabworks.api.entity.Message;

import java.util.List;

public interface MessageService {

    // Send a private message
    Message sendPrivateMessage(Message message);

    // Send a project message
    Message sendProjectMessage(Message message);

    // Get conversation between two users
    List<Message> getPrivateConversation(Long senderId, Long receiverId);

    // Get all messages of a project
    List<Message> getProjectMessages(Long projectId);

}