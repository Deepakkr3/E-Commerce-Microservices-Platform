package com.dk.auth.auth_app_backend.dto;

public record LoginResponse(
        String accesToken,
        long  expiresat,
        String refreshToken,

        String type,
        UserDto user
) {

    public static LoginResponse from(  String accesToken,
                                       long  expiresat,
                                       String refreshToken,

                                       String type,
                                       UserDto user)
    {
        return new LoginResponse(accesToken,expiresat,refreshToken,"Bearer",user);
    }
}
