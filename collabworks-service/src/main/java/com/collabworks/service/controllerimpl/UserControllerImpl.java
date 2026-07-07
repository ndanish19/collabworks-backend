package com.collabworks.service.controllerimpl;

import com.collabworks.api.controller.UserController;
import com.collabworks.api.entity.User;
import com.collabworks.service.service.impl.UserServiceImpl;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserControllerImpl implements UserController {

    private final UserServiceImpl userService;

    public UserControllerImpl(UserServiceImpl userService) {
        this.userService = userService;
    }

    @Override
    @PostMapping
    public User createUser(@RequestBody User user) {
        return userService.createUser(user);
    }

    @Override
    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @Override
    @GetMapping("/{id}")
    public Optional<User> getUserById(@PathVariable("id") Long id) {
        return userService.getUserById(id);
    }

    @Override
    @PutMapping("/{id}")
    public User updateUser(@PathVariable("id") Long id,
                           @RequestBody User user) {

        user.setId(id);

        return userService.updateUser(user);
    }

    @Override
    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable("id") Long id) {

        userService.deleteUser(id);

    }
}