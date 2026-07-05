package com.collabworks.controller;

import com.collabworks.dto.ApiResponse;
import com.collabworks.dto.LoginRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;

public interface AuthController {

    ResponseEntity<ApiResponse<String>> login(
            @Valid @RequestBody LoginRequest request);

}