package com.collabworks.controller;

import com.collabworks.entity.User;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Optional;

public interface UserController {

    User createUser(@RequestBody User user);

    List<User> getAllUsers();

    Optional<User> getUserById(@PathVariable Long id);

    User updateUser(@PathVariable Long id,
                    @RequestBody User user);

    void deleteUser(@PathVariable Long id);

}