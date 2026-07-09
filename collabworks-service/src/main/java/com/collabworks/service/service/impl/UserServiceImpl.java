package com.collabworks.service.service.impl;

import com.collabworks.api.entity.Role;
import com.collabworks.api.entity.User;
import com.collabworks.service.exception.ResourceNotFoundException;
import com.collabworks.service.repository.RoleRepository;
import com.collabworks.service.repository.UserRepository;
import com.collabworks.service.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository,
                           RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public User createUser(User user) {

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCreatedAt(LocalDateTime.now());

        Role role = roleRepository.findById(user.getRole().getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Role not found"));

        user.setRole(role);

        return userRepository.save(user);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public User updateUser(User user) {

        User existingUser = userRepository.findById(user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        existingUser.setName(user.getName());
        existingUser.setEmail(user.getEmail());

        existingUser.setPassword(
                passwordEncoder.encode(user.getPassword())
        );

        Role role = roleRepository.findById(user.getRole().getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Role not found"));

        existingUser.setRole(role);

        return userRepository.save(existingUser);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteUser(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        userRepository.delete(user);
    }
}