package com.dk.auth.auth_app_backend.cofig;


import com.dk.auth.auth_app_backend.Security.JwtAuthanticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import tools.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private Logger logger=Logger.getLogger(SecurityConfig.class.getName());
    @Autowired
    private JwtAuthanticationFilter jwtAuthanticationFilter;


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
                http
                    .cors(Customizer.withDefaults()).csrf(csrf->csrf.disable())
                        .cors(Customizer.withDefaults())
                        .sessionManagement(sm->sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                        .authorizeHttpRequests(auth->auth.requestMatchers("/api/v1/auth/**").permitAll())

                        .authorizeHttpRequests(auth->auth.anyRequest().authenticated())
//                        .httpBasic(Customizer.withDefaults());
                        .exceptionHandling(ex->ex.authenticationEntryPoint((request, response, authException) ->

                                {
                                    Object errorAttr = request.getAttribute("error");
                                    String errorMessage = (errorAttr != null)
                                        ? errorAttr.toString()
                                        : "Unauthorized - Missing or invalid token";
                                    authException.printStackTrace();
                                    response.setStatus(401);
                                    response.setContentType("application/json");
                                    String message="Unauthorized "+authException.getMessage();
                                    Map error=new HashMap<>();
                                    error.put("error",errorMessage);
                                    error.put("status",401);
                                    response.getWriter().write(new ObjectMapper().writeValueAsString(error));

                                }
                                ))
                        .addFilterBefore(jwtAuthanticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();

    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }
    @Bean
    public AuthenticationManager authenticationManagerBean(AuthenticationConfiguration configuration){
        return configuration.getAuthenticationManager();
    }


}
