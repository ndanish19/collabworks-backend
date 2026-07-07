package com.collabworks.service.repository;

import com.collabworks.api.entity.Message;
import com.collabworks.api.entity.Project;
import com.collabworks.api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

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

}
