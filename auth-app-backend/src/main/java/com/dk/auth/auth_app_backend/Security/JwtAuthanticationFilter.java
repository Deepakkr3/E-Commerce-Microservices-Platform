package com.dk.auth.auth_app_backend.Security;

import com.dk.auth.auth_app_backend.repo.IUserRepo;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jws;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthanticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final IUserRepo userRepo;
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {


      String header=request.getHeader("Authorization");
      if(header==null || !header.startsWith("Bearer ")){
          filterChain.doFilter(request,response);
          return;


      }
        log.info("JWT Filter triggered for header: {}", header);
      if(header!=null && header.startsWith("Bearer ")){
          String token=header.substring(7);
           try{
               Jws<Claims> claims=jwtService.parseToken(token);
               Claims payload=claims.getPayload();
               //check for  access token
               if(!jwtService.isAccessToken(token)){
                   filterChain.doFilter(request,response);
                   return ;

               }
               String userId=payload.getSubject();
               UUID userUUID=UUID.fromString(userId);
               userRepo.findById(userUUID).ifPresent(user -> {

                   if(user.isEnabled()){
                       List<GrantedAuthority> authorities=user.getRoles()==null?List.of():
                               user.getRoles().stream()
                                       .map(role->new SimpleGrantedAuthority(role.getName())).collect(Collectors.toList());
                       UsernamePasswordAuthenticationToken authenticationToken=new UsernamePasswordAuthenticationToken(
                               user.getEmail(),null,authorities);
                       authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                       //set authantication to security context
                       if(SecurityContextHolder.getContext().getAuthentication()==null)
                           SecurityContextHolder.getContext().setAuthentication(authenticationToken);

                   }

               });


           }catch (ExpiredJwtException e){
               request.setAttribute("error","Token has expired");
               request.setAttribute("error", "Invalid or expired JWT token");


           } catch (Exception e){
               request.setAttribute("error","Token is not valid");
               request.setAttribute("error", "Invalid or expired JWT token");


           }
      }
      filterChain.doFilter(request,response);
    }
   @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        return  request.getRequestURI().startsWith("/api/v1/auth");
    }

}
