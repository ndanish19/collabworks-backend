package com.collabworks.api.controller;

import com.collabworks.api.entity.Message;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

public interface MessageController {

    // Private Chat
    Message sendPrivateMessage(@RequestBody Message message);

    List<Message> getPrivateConversation(
            @PathVariable("senderId") Long senderId,
            @PathVariable("receiverId") Long receiverId
    );

    // Project Chat
    Message sendProjectMessage(@RequestBody Message message);

    List<Message> getProjectMessages(
            @PathVariable("projectId") Long projectId
    );

}