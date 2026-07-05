package com.collabworks.serviceimpl;

import com.collabworks.dto.ApiResponse;
import com.collabworks.dto.LoginRequest;
import com.collabworks.entity.User;
import com.collabworks.repository.UserRepository;
import com.collabworks.security.JwtService;
import com.collabworks.service.AuthService;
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