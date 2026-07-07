package com.collabworks.api.controller;

import com.collabworks.api.entity.User;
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

}