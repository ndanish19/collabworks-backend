package com.collabworks.service.service.impl;

import com.collabworks.api.dto.LoginRequest;
import com.collabworks.api.entity.User;
import com.collabworks.api.wrapper.ApiResponse;
import com.collabworks.service.security.JwtService;
import com.collabworks.service.repository.UserRepository;
import com.collabworks.service.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Override
    public ApiResponse<String> login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail()).orElse(null);

        if (user == null) {
            return new ApiResponse<>(
                    false,
                    "User not found",
                    null
            );
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return new ApiResponse<>(
                    false,
                    "Invalid Password",
                    null
            );
        }

        String token = jwtService.generateToken(user.getEmail());

        return new ApiResponse<>(
                true,
                "Login Successful",
                token
        );
    }
}