package com.dk.auth.auth_app_backend.dto;

public record ErrorResponse(
        String message,
        String error,
        int status) {


}
