package com.dk.auth.auth_app_backend.exception;

public class ResourceNotFoundExep extends RuntimeException {
    public ResourceNotFoundExep(String message) {
        super(message);
    }

    public ResourceNotFoundExep() {
        super("Resource not found!!");
    }

}
