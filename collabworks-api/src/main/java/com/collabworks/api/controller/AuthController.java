package com.collabworks.api.controller;

import com.collabworks.api.dto.LoginRequest;
import com.collabworks.api.wrapper.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;

public interface AuthController {

    ResponseEntity<ApiResponse<String>> login(
            @Valid @RequestBody LoginRequest request
    );

}