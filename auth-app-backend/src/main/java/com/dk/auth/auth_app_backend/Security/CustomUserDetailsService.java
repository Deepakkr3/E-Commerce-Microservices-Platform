package com.dk.auth.auth_app_backend.Security;


import com.dk.auth.auth_app_backend.exception.ResourceNotFoundExep;
import com.dk.auth.auth_app_backend.repo.IUserRepo;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
  private final IUserRepo userRepo;


    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepo.findByEmail(email).orElseThrow(()->new ResourceNotFoundExep("user not found with email "+email));

    }
}
