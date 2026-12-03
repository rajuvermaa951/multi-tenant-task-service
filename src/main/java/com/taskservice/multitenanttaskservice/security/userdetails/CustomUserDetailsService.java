package com.taskservice.multitenanttaskservice.security.userdetails;

import com.taskservice.multitenanttaskservice.entity.Users.User;
import com.taskservice.multitenanttaskservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    
    private final UserRepository userRepository;

    
    @Override
    public CustomUserDetails loadUserByUsername(@NonNull String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmailAndIsDeletedFalse(email).orElseThrow(
                () -> new UsernameNotFoundException("user not found with email: " + email)
        );
        return new CustomUserDetails(user);
    }
    
    public CustomUserDetails loadUserByUserCode(@NonNull String userCode) throws UsernameNotFoundException {
        User user = userRepository.findByUserCode(userCode).orElseThrow(
                () -> new UsernameNotFoundException("user not found with userCode: " + userCode)
        );
        return new CustomUserDetails(user);
    }
    public CustomUserDetails findUserForAuthentication(@NonNull String userCode) throws UsernameNotFoundException {
        User user = userRepository.findUserForAuthentication(userCode).orElseThrow(
                () ->  new UsernameNotFoundException("user not found with userCode: " + userCode)
        );
        
        return new CustomUserDetails(user);
    }
}
