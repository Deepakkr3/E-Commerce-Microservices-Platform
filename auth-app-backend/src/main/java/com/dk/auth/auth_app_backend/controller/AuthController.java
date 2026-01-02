package com.dk.auth.auth_app_backend.controller;


import com.dk.auth.auth_app_backend.Security.JwtService;
import com.dk.auth.auth_app_backend.dto.LoginRequest;
import com.dk.auth.auth_app_backend.dto.LoginResponse;
import com.dk.auth.auth_app_backend.dto.RefreshTokenRequest;
import com.dk.auth.auth_app_backend.dto.UserDto;
import com.dk.auth.auth_app_backend.entities.RefreshToken;
import com.dk.auth.auth_app_backend.entities.User;
import com.dk.auth.auth_app_backend.exception.ResourceNotFoundExep;
import com.dk.auth.auth_app_backend.repo.IUserRepo;
import com.dk.auth.auth_app_backend.repo.RefreshTokenRepo;
import com.dk.auth.auth_app_backend.service.AuthService;
import com.dk.auth.auth_app_backend.service.CookieService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin(origins = "*")
public class AuthController {
        private final AuthenticationManager authenticateManager;
    private final AuthService authService;
    private IUserRepo userRepo;
    private final JwtService jwtService;
    private final ModelMapper modelMapper;
    private final RefreshTokenRepo refreshTokenRepo;
    private final CookieService cookieService;


    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(
           @RequestBody(required = false) RefreshTokenRequest refreshTokenRequest,
           HttpServletRequest request,
           HttpServletResponse response
    ){
         String refreshToken=readRefreshTokenFromBody(refreshTokenRequest,request).orElseThrow(()->new BadCredentialsException("refresh token is missing"));
        if(!jwtService.isRefressToken(refreshToken)){
            throw new BadCredentialsException("refresh token is invalid");
        }
        String getJti=jwtService.getJtID(refreshToken);
        UUID userId=jwtService.getUserId(refreshToken);
        User user=userRepo.findById(userId).orElseThrow(()->new BadCredentialsException("user not found"));
        RefreshToken refreshToken1=refreshTokenRepo.findByJti(getJti).orElseThrow(()->new BadCredentialsException("refresh token is invalid by jtid"));
        if(refreshToken1.isRevoked()){
            throw new BadCredentialsException("refresh token is revoked");
        }
        if(refreshToken1.getExpiresAt().isBefore(Instant.now())) {
            throw new BadCredentialsException("refresh token is expired");

        }
        if(!refreshToken1.getUser().getId().equals(user.getId())) {
            throw new BadCredentialsException("user is not valid");
        }

        //totate refresh token
        refreshToken1.setRevoked(true);
        String newJtid=UUID.randomUUID().toString();
        refreshToken1.setReplacedByToken(newJtid);
        refreshTokenRepo.save(refreshToken1);
        User user1=refreshToken1.getUser();
        Instant refreshTokenExpiryTime = Instant.now()
                .plusSeconds(jwtService.getRefreshTokenExpiration());
        RefreshToken newRefreshToken= RefreshToken.builder()
                .jti(newJtid)
                .user(user1)
                .createdAt(Instant.now())
                .expiresAt(refreshTokenExpiryTime)
                .revoked(false)
                .build();


        refreshTokenRepo.save(newRefreshToken);
        String newaccess=jwtService.createAccessToken(user);
        String newrefreshTokenString=jwtService.createRefreshToken(user,newRefreshToken.getJti());
        //use cookie service to set refresh token
        cookieService.setRefreshTokenCookie(response,newrefreshTokenString,(int)jwtService.getRefreshTokenExpiration());
        cookieService.addNoStoreHeader(response);

        LoginResponse loginResponse= LoginResponse.from(newaccess,jwtService.getAccesTokenEexpiration(),newrefreshTokenString,"Bearer",modelMapper.map(user,UserDto.class));
        return ResponseEntity.ok(loginResponse);



    }

    @PostMapping("/logout")
   public ResponseEntity<Void> logout(HttpServletRequest logoutRequest, HttpServletResponse response){
        readRefreshTokenFromBody(null,logoutRequest).
                ifPresent(refreshToken->{
                    if(jwtService.isRefressToken(refreshToken)){
                        String getJti=jwtService.getJtID(refreshToken);
                        refreshTokenRepo.findByJti(getJti).ifPresent(refreshToken1 -> {
                                    refreshToken1.setRevoked(true);
                                    refreshTokenRepo.save(refreshToken1);
                        });
                    }
                }
                );
        cookieService.clearRefreshTokenCookie(response);
        cookieService.addNoStoreHeader(response);
        SecurityContextHolder.clearContext();
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(null);
    }
    private Optional<String> readRefreshTokenFromBody(RefreshTokenRequest refreshTokenRequest, HttpServletRequest request) {
        //refresh token from cookie
        if(request.getCookies()!=null){
            return Arrays.stream(request.getCookies())
                    .filter(cookie -> cookie.getName().equals("refreshToken"))
                    .map(Cookie::getValue)
                    .findFirst();
        }
        //refresh token from body
        if(refreshTokenRequest!=null) {
            return Optional.of(refreshTokenRequest.getRefreshToken());

        }
        //refresh header
        String refreshHeader=request.getHeader("X-REFRESH-HEADER");
        if(refreshHeader!=null){
            return Optional.of(refreshHeader.trim());
        }
        return Optional.empty();

    }


    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest, HttpServletResponse response){
        //authanticate user
        Authentication authentication=authanticate(loginRequest);
        System.out.println("authentication: "+authentication);
        User user=userRepo.findByEmail(loginRequest.email()).orElseThrow(()->new ResourceNotFoundExep("User not found"));
        if(!user.isEnabled()){
            throw  new DisabledException("User is not enabled");
        }
        Instant refreshTokenExpiryTime = Instant.now()
                .plusSeconds(jwtService.getRefreshTokenExpiration());
        String jti= UUID.randomUUID().toString();
        RefreshToken refreshToken= RefreshToken.builder()
                .jti(jti)
                .user(user)
                .createdAt(Instant.now())
                .expiresAt(refreshTokenExpiryTime)
                .revoked(false)
                .build();

        refreshTokenRepo.save(refreshToken);
        String access=jwtService.createAccessToken(user);
        String refreshTokenString=jwtService.createRefreshToken(user,refreshToken.getJti());
      //use cookie service to set refresh token
        cookieService.setRefreshTokenCookie(response,refreshTokenString,(int)jwtService.getRefreshTokenExpiration());
        cookieService.addNoStoreHeader(response);

       LoginResponse loginResponse= LoginResponse.from(access,jwtService.getAccesTokenEexpiration(),refreshTokenString,"Bearer",modelMapper.map(user,UserDto.class));
      return ResponseEntity.ok(loginResponse);



    }

    private Authentication authanticate(LoginRequest loginRequest) {
        try{
            return authenticateManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.email(),loginRequest.password()));


        }catch (Exception e) {
            throw new BadCredentialsException("Invalid username or password from authantication");
        }
    }

    @PostMapping("/register")
    public ResponseEntity<UserDto> register(@RequestBody UserDto userDto){
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(userDto));
    }
    @GetMapping("/greet")
    public String greet(){
        return "Hello this is auth service";
    }
}
