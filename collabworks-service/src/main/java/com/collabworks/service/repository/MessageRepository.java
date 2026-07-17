package com.collabworks.service.repository;

import com.collabworks.api.entity.Message;
import com.collabworks.api.entity.Project;
import com.collabworks.api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {

    // Private conversation
    List<Message> findBySenderAndReceiverOrSenderAndReceiverOrderBySentAtAsc(
            User sender1,
            User receiver1,
            User sender2,
            User receiver2
    );

    // Project chat
    List<Message> findByProjectOrderBySentAtAsc(Project project);

    // Distinct users the given user has privately messaged with (either direction)
    @org.springframework.data.jpa.repository.Query(
            "SELECT DISTINCT m.receiver FROM Message m " +
                    "WHERE m.messageType = com.collabworks.api.enums.MessageType.PRIVATE " +
                    "AND m.sender = :user"
    )
    List<User> findReceiversByCurrentUserAsSender(@org.springframework.data.repository.query.Param("user") User user);

    @org.springframework.data.jpa.repository.Query(
            "SELECT DISTINCT m.sender FROM Message m " +
                    "WHERE m.messageType = com.collabworks.api.enums.MessageType.PRIVATE " +
                    "AND m.receiver = :user"
    )
    List<User> findSendersByCurrentUserAsReceiver(@org.springframework.data.repository.query.Param("user") User user);
}