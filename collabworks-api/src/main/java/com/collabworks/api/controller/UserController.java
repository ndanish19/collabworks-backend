package com.collabworks.api.controller;

import com.collabworks.api.dto.CurrentUserDTO;
import com.collabworks.api.dto.UserSummaryDTO;
import com.collabworks.api.entity.User;
import com.collabworks.api.wrapper.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Optional;

public interface UserController {

    User createUser(@RequestBody User user);

    List<User> getAllUsers();

    Optional<User> getUserById(@PathVariable("id") Long id);

    User updateUser(
            @PathVariable("id") Long id,
            @RequestBody User user
    );

    void deleteUser(@PathVariable("id") Long id);

    ResponseEntity<ApiResponse<CurrentUserDTO>> getCurrentUser(Authentication authentication);

    List<User> getEmployees();
    List<User> getUsersByRole(@PathVariable("role") String role);
    List<UserSummaryDTO> getUsersForChatDirectory();

}