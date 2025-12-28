package com.dk.auth.auth_app_backend.controller;

import com.dk.auth.auth_app_backend.dto.UserDto;
import com.dk.auth.auth_app_backend.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/users")
public class UserController {
    private final UserService userService;
    //TODO: add user controller
    @PostMapping("/register")
    public ResponseEntity<UserDto> saveUser( @RequestBody UserDto userDto){
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(userDto));
    }

    @GetMapping
    public ResponseEntity<List<UserDto>> getAllUsers(){
        return ResponseEntity.status(200).body(userService.getAllUsers());
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<UserDto> getUserByEmail(@PathVariable String email){
        return ResponseEntity.status(200).body(userService.geUserByEmail(email));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getUserById(@PathVariable UUID id){
        return ResponseEntity.status(200).body(userService.getUserById(id));
    }
    @PutMapping("/{id}")
    public ResponseEntity<UserDto> updateUserById(@PathVariable UUID id,@RequestBody UserDto userDto){
        return ResponseEntity.status(200).body(userService.updateUserById(id,userDto));
        }
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable UUID id){
        userService.deleteUserById(id);
        return ResponseEntity.status(200).body("User deleted successfully");
    }
}
