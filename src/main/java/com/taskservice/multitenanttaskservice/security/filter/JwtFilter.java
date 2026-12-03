package com.taskservice.multitenanttaskservice.security.filter;

import com.taskservice.multitenanttaskservice.security.userdetails.CustomUserDetails;
import com.taskservice.multitenanttaskservice.security.userdetails.CustomUserDetailsService;
import com.taskservice.multitenanttaskservice.security.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {
    
   private final JwtUtils jwtUtils;
   private final CustomUserDetailsService userDetailsService;
   
    
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
       
       String authHeader = request.getHeader("Authorization");
       if(authHeader == null || !authHeader.startsWith("Bearer "))
       {
           filterChain.doFilter(request, response);
           return;
       }
       String token = authHeader.substring(7);
        try {
        Claims claims = jwtUtils.validateAndExtractClaims(token);
        
        String userCode = claims.getSubject();
           if (userCode != null && SecurityContextHolder.getContext().getAuthentication() == null) {
               CustomUserDetails userDetails = userDetailsService.findUserForAuthentication(userCode);
               if (userDetails == null) {
                   // authentication could not be established
                   // return 401 / invoke authentication failure handling
                   return;
               }
                   
                   UsernamePasswordAuthenticationToken authentication =
                           new UsernamePasswordAuthenticationToken(
                                   userDetails,
                                   null,
                                   userDetails.getAuthorities()
                           );
                   authentication.setDetails(
                           new WebAuthenticationDetailsSource()
                                   .buildDetails(request)
                   );
                   
                   SecurityContextHolder.getContext().setAuthentication(authentication);
               
           }
       }catch (ExpiredJwtException e) {
            
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("""
        {
            "success": false,
            "message": "Token has expired"
        }
        """);
            return;
            
        } catch (JwtException e) {
            
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("""
        {
            "success": false,
            "message": "Invalid token"
        }
        """);
            return;
        }
       filterChain.doFilter(request, response);
    
    }
}
