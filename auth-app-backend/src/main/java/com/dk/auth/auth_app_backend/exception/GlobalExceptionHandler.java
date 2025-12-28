package com.dk.auth.auth_app_backend.exception;


import com.dk.auth.auth_app_backend.dto.ApiError;
import com.dk.auth.auth_app_backend.dto.ErrorResponse;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundExep.class)
    public ResponseEntity<ErrorResponse> handlResourceNotFoundException(ResourceNotFoundExep ex){
        ErrorResponse error=new ErrorResponse(ex.getMessage(),"Resource not found",404);
        return ResponseEntity.status(404).body(error);

    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handlIllegalArgumentExceptionException(IllegalArgumentException ex){
        ErrorResponse error=new ErrorResponse(ex.getMessage(),"IllegalArgumentException", 400);
        return ResponseEntity.status(400).body(error);

    }

    @ExceptionHandler({
            UsernameNotFoundException.class,
            BadCredentialsException.class,
            CredentialsExpiredException.class,
            DisabledException.class,
            JwtException.class
    })
    public ResponseEntity<ApiError> handlException(Exception ex , HttpServletRequest request){
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiError.of(HttpStatus.UNAUTHORIZED.value(),ex.getMessage(),ex.getLocalizedMessage(),request.getRequestURI()))
                ;

    }
}
