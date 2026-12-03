package com.taskservice.multitenanttaskservice.auth;

import com.taskservice.multitenanttaskservice.security.userdetails.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class SecurityUserContext {
    
    public static UserContext getCurrentUser() {
        
        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();
        
        assert authentication != null;
        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();
        
        assert userDetails != null;
        return new UserContext(
                userDetails.getUserCode(),
                userDetails.getUsername(),
                userDetails.getUserType(),
                userDetails.getTenantId()
        );
    }
}
