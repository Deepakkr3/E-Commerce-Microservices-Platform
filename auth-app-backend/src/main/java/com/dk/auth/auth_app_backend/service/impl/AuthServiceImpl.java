package com.dk.auth.auth_app_backend.service.impl;

import com.dk.auth.auth_app_backend.dto.UserDto;
import com.dk.auth.auth_app_backend.service.AuthService;
import com.dk.auth.auth_app_backend.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;


@Service
@AllArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserService userService;
    @Override
    public UserDto register(UserDto userDto) {
        //varify email
        //varify password
        //assign default role
        //encrypt password
        return userService.createUser(userDto);


    }
}
