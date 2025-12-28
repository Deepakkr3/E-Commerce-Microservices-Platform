package com.dk.auth.auth_app_backend.service;

import com.dk.auth.auth_app_backend.dto.UserDto;

public interface AuthService {
    UserDto register(UserDto userDto);
}
