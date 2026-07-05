package com.collabworks.service;

import com.collabworks.dto.ApiResponse;
import com.collabworks.dto.LoginRequest;

public interface AuthService {

    ApiResponse<String> login(LoginRequest request);

}