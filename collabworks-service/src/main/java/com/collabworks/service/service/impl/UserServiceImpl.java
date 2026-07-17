package com.collabworks.service.service.impl;

import com.collabworks.api.dto.CurrentUserDTO;
import com.collabworks.api.entity.Role;
import com.collabworks.api.entity.User;
import com.collabworks.service.exception.ResourceNotFoundException;
import com.collabworks.service.repository.RoleRepository;
import com.collabworks.service.repository.UserRepository;
import com.collabworks.service.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import com.collabworks.api.dto.UserSummaryDTO;
import java.util.stream.Collectors;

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

        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            existingUser.setPassword(
                    passwordEncoder.encode(user.getPassword())
            );
        }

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

    @Override
    public CurrentUserDTO getCurrentUser(Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        return new CurrentUserDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().getRoleName()
        );
    }
    @Override
    @PreAuthorize("hasAnyRole('MANAGER','TEAM_LEAD')")
    public List<User> getEmployees() {

        return userRepository.findByRole_RoleName("EMPLOYEE");

    }
    @Override
    @PreAuthorize("hasRole('MANAGER')")
    public List<User> getUsersByRole(String role) {

        return userRepository.findByRole_RoleName(role);

    }

    @Override
    public List<UserSummaryDTO> getUsersForChatDirectory() {
        return userRepository.findAll().stream()
                .map(u -> new UserSummaryDTO(
                        u.getId(),
                        u.getName(),
                        u.getRole() != null ? u.getRole().getRoleName() : null
                ))
                .collect(Collectors.toList());
    }
}