package com.dk.auth.auth_app_backend.Security;

import com.dk.auth.auth_app_backend.entities.Role;
import com.dk.auth.auth_app_backend.entities.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Getter
@Setter

public class JwtService {


    private final SecretKey secretKey;
    private final String issuer;
    private final long accesTokenEexpiration;
    private final long refreshTokenExpiration;
//    private final String refreshTokenCookieName;
//    private final boolean cookieSecure;
//    private final String cookiePath;
//    private final SecretKey refreshSecretKey;


    public JwtService(@Value("${security.jwt.expiration}") long accesTokenEexpiration,
                      @Value("${security.jwt.refresh-expiration}") long refreshTokenExpiration,
                      @Value("${security.jwt.issuer}") String issuer,
                      @Value("${security.jwt.secret}") String secretKey
                       ) {
        if(secretKey.isBlank() || secretKey.length()<64){
            throw new IllegalStateException("JWT secret key is blank or too short");
        }
        this.secretKey= Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
        this.accesTokenEexpiration= accesTokenEexpiration;
        this.refreshTokenExpiration= refreshTokenExpiration;
        this.issuer=issuer;
        //genrate token


        }

        public String createAccessToken(User user){
            Instant instant=Instant.now();
            List<String> roles=user.getRoles()==null?List.of():
                    user.getRoles().stream().map(Role::getName).toList();
            long expiryMillis = Instant.now().toEpochMilli() + accesTokenEexpiration * 1000;
            return Jwts.builder()
                    .id(UUID.randomUUID().toString())
                    .subject(user.getId().toString())
                    .issuedAt(Date.from(instant))
                    .issuer(issuer)
                    .setExpiration(new Date(expiryMillis))
                    .claims(Map.of(
                            "email",user.getEmail(),
                            "roles",roles,
                            "type","accessToken"
                    ))
                    .signWith(secretKey, SignatureAlgorithm.HS512)

                    .compact();


        }

        public String createRefreshToken(User user ,String jid){

            Instant instant=Instant.now();
            List<String> roles=user.getRoles()==null?List.of():
                    user.getRoles().stream().map(Role::getName).toList();
            long expiryMillis = Instant.now().toEpochMilli() + refreshTokenExpiration * 1000;

            return Jwts.builder()
                    .id(jid)
                    .subject(user.getId().toString())
                    .issuedAt(Date.from(instant))
                    .issuer(issuer)
                    .setExpiration(new Date(expiryMillis))
                    .claim("type","refreshToken")
                    .signWith(secretKey, SignatureAlgorithm.HS512)

                    .compact();
        }

        public Jws<Claims> parseToken(String token){

        try{
           if(token==null ||token.isBlank()){
               throw new JwtException("Token is null or empty");
           }


            return Jwts.parser().setSigningKey(secretKey).build().parseSignedClaims(token);
        }catch (JwtException e){
            throw e;

        }


        }
        public boolean isAccessToken(String token){
        Claims c=parseToken(token).getPayload();
        return "accessToken".equals(c.get("type"));
        }

    public boolean isRefressToken(String token){
        Claims c=parseToken(token).getPayload();
        return "refreshToken".equals(c.get("type"));
    }
    public UUID getUserId(String token){
        return UUID.fromString(parseToken(token).getPayload().getSubject());
    }
    public String getJtID(String token){
        return parseToken(token).getPayload().getId();
    }
    public String getEmail(String token){
        return parseToken(token).getPayload().get("email").toString();
    }
    public List<String> getRoles(String token) {
        return parseToken(token).getPayload().get("roles", List.class);
    }

    }


