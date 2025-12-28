package com.dk.auth.auth_app_backend.dto;

import com.dk.auth.auth_app_backend.entities.Provider;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class UserDto {

    private UUID id;

    private String email;
    private String password;
    private String name;
    private String image;
    private Boolean isEnable;
    private Instant createdAt= Instant.now();
    private Instant updatedAt= Instant.now();
    private Provider provider=Provider.LOCAL;


    private Set<RoleDto> roles = new HashSet<>();
}
