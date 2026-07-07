package com.collabworks.service.controllerimpl;

import com.collabworks.api.controller.AuthController;
import com.collabworks.api.dto.LoginRequest;
import com.collabworks.api.wrapper.ApiResponse;
import com.collabworks.service.service.impl.AuthServiceImpl;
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
    public ResponseEntity<ApiResponse<String>> login(@Valid @RequestBody LoginRequest request) {

        ApiResponse<String> response = authService.login(request);

        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        }

        if ("User not found".equals(response.getMessage())) {
            return ResponseEntity.status(404).body(response);
        }

        return ResponseEntity.status(401).body(response);
    }
}