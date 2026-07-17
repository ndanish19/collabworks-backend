package com.collabworks.service.service;

import com.collabworks.api.dto.CurrentUserDTO;
import com.collabworks.api.dto.UserSummaryDTO;
import com.collabworks.api.entity.User;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Optional;

public interface UserService {

    User createUser(User user);

    List<User> getAllUsers();

    Optional<User> getUserById(Long id);

    User updateUser(User user);

    void deleteUser(Long id);

    CurrentUserDTO getCurrentUser(Authentication authentication);
    List<User> getEmployees();
    List<User> getUsersByRole(String role);
    List<UserSummaryDTO> getUsersForChatDirectory();
}