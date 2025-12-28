package com.dk.auth.auth_app_backend.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;


@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)

    private UUID id= UUID.randomUUID();
    @Column(name = "role_name", nullable = false, unique = true)
    private String name;

}
