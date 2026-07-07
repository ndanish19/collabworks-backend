package com.collabworks.service.service;

import com.collabworks.api.dto.LoginRequest;
import com.collabworks.api.wrapper.ApiResponse;

public interface AuthService {

    ApiResponse<String> login(LoginRequest request);

}