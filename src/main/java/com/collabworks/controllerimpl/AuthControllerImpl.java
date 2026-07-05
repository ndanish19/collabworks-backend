package com.collabworks.controllerimpl;

import com.collabworks.controller.AuthController;
import com.collabworks.dto.ApiResponse;
import com.collabworks.dto.LoginRequest;
import com.collabworks.serviceimpl.AuthServiceImpl;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthControllerImpl implements AuthController {

    @Autowired
    private AuthServiceImpl authService;

    @Override
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<String>> login(
            @Valid @RequestBody LoginRequest request) {

        ApiResponse<String> response = authService.login(request);

        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        }

        if (response.getMessage().equals("User not found")) {
            return ResponseEntity.status(404).body(response);
        }

        return ResponseEntity.status(401).body(response);
    }
}