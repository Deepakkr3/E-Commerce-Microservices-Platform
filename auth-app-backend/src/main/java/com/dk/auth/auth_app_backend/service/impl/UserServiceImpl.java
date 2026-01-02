package com.dk.auth.auth_app_backend.service.impl;

import com.dk.auth.auth_app_backend.cofig.SecurityConfig;
import com.dk.auth.auth_app_backend.dto.UserDto;
import com.dk.auth.auth_app_backend.entities.Provider;
import com.dk.auth.auth_app_backend.entities.User;
import com.dk.auth.auth_app_backend.exception.ResourceNotFoundExep;
import com.dk.auth.auth_app_backend.repo.IUserRepo;
import com.dk.auth.auth_app_backend.service.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final IUserRepo userRepository;
    private final ModelMapper modelMapper;
    private final SecurityConfig securityConfig;
    @Override
    public UserDto createUser(UserDto userDto) {
        if(userDto.getEmail().isBlank() || userDto.getPassword().isBlank()){
            throw new IllegalArgumentException("Email or password is blank");
        }
        if(userRepository.existsByEmail(userDto.getEmail())){
            throw new IllegalArgumentException("Email already exists");
        }
        userDto.setPassword(securityConfig.passwordEncoder().encode(userDto.getPassword()));
        User user=modelMapper.map(userDto,User.class);
        user.setIsEnable(true);
        user.setProvider(user.getProvider()!=null?user.getProvider(): Provider.LOCAL);
       //assign role
        return modelMapper.map(userRepository.save(user),UserDto.class);

    }

    @Override
    public UserDto updateUserById(UUID id,UserDto userDto) {

        User user=userRepository.findById(id).orElseThrow(()->new ResourceNotFoundExep("User not found"));
        if(userDto.getEmail().isBlank() || userDto.getPassword().isBlank()){
            throw new IllegalArgumentException("Email or password is blank");
        }
       //password encryption TODO
        user.setPassword(userDto.getPassword());
        user.setName(userDto.getName());
        user.setImage(userDto.getImage());
        user.setUpdatedAt(Instant.now());
        return modelMapper.map(userRepository.save(user),UserDto.class);

    }


    @Override
    public UserDto geUserByEmail(String email) {
        if(email.isBlank()){
            throw new ResourceNotFoundExep("Email is blank");
        }
        User user=userRepository.findByEmail(email).orElseThrow(()-> new ResourceNotFoundExep("User not found by given email "+email));
        return modelMapper.map(user,UserDto.class);
    }

    @Override
    public UserDto getUserById(UUID id) {
        User user=userRepository.findById(id).orElseThrow(()->new ResourceNotFoundExep("User not found by given id "+id));
        return modelMapper.map(user,UserDto.class);
    }

    @Override
    public void deleteUserById(UUID id) {
        User user=userRepository.findById(id).orElseThrow(()->new ResourceNotFoundExep("User not found by given id "+id));
        userRepository.delete(user);


    }

    @Override
    @Transactional
    public List<UserDto> getAllUsers() {
        return userRepository.findAll()
                .stream().
                map(user -> modelMapper.map(user, UserDto.class)).
                collect(Collectors.toList());
    }
}
