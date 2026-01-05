package com.example.GATEWAY_SERVER.config;


import org.springframework.context.annotation.Bean;

public class SecurityConfig {
    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {

        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .authorizeExchange(exchange -> exchange
                        .pathMatchers(
                                "/api/auth/**",   // allow login and register
                                "/actuator/**",
                                "/eureka/**"
                        ).permitAll()
                        .anyExchange().authenticated()
                )
                .build();
    }
}
}



