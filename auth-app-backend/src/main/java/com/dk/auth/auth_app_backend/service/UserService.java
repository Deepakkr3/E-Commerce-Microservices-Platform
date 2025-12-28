package com.dk.auth.auth_app_backend.service;

import com.dk.auth.auth_app_backend.dto.UserDto;

import java.util.List;
import java.util.UUID;

public interface UserService {

    UserDto createUser(UserDto userDto);
    UserDto updateUserById(UUID id,UserDto userDto);
    UserDto geUserByEmail(String email);
    UserDto getUserById(UUID id);
    void deleteUserById(UUID id);
    List<UserDto> getAllUsers();
}
