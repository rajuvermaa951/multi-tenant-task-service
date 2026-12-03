package com.taskservice.multitenanttaskservice.security.contrller;

import com.taskservice.multitenanttaskservice.dto.ApiResponse;
import com.taskservice.multitenanttaskservice.dto.SignupRequestDTO;
import com.taskservice.multitenanttaskservice.security.dto.LoginRequestDto;
import com.taskservice.multitenanttaskservice.security.dto.RefreshTokenRequestDto;
import com.taskservice.multitenanttaskservice.security.service.UsersService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final UsersService usersService;

    
    
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> login(@RequestBody LoginRequestDto loginRequestDto) {
      
        return usersService.login(loginRequestDto);
    }
    
    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<?>> signup(@Valid @RequestBody SignupRequestDTO signupRequestDTO) {
      
        return usersService.signup(signupRequestDTO);
    }
    
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<?>> refreshToken(@Valid @RequestBody RefreshTokenRequestDto refreshDto) {
      
        return usersService.refreshToken(refreshDto);
    }
    
}
