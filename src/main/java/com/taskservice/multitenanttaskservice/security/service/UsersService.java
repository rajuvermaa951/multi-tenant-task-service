package com.taskservice.multitenanttaskservice.security.service;

import com.taskservice.multitenanttaskservice.dto.ApiResponse;
import com.taskservice.multitenanttaskservice.dto.SignupRequestDTO;
import com.taskservice.multitenanttaskservice.dto.user.TenantUserDto;
import com.taskservice.multitenanttaskservice.security.dto.LoginRequestDto;
import com.taskservice.multitenanttaskservice.security.dto.RefreshTokenRequestDto;
import com.taskservice.multitenanttaskservice.security.userdetails.CustomUserDetails;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;

public interface UsersService {
    
    ResponseEntity<ApiResponse<?>> login(LoginRequestDto loginRequestDto);
    
    ResponseEntity<ApiResponse<?>> signup(SignupRequestDTO loginRequestDto);
    
    ResponseEntity<ApiResponse<?>> getMyInformation(CustomUserDetails userDetails);
    
    ResponseEntity<ApiResponse<?>> getTenantUsers(TenantUserDto dto);
    
    ResponseEntity<ApiResponse<?>> createTenantUser(@Valid TenantUserDto dto);
    
    ResponseEntity<ApiResponse<?>> updateTenantUser(Long id, @Valid TenantUserDto dto);
    
    ResponseEntity<ApiResponse<?>> deleteTenantUser(Long id, TenantUserDto dto);
    
    ResponseEntity<ApiResponse<?>> getUser(Long id);
    
    ResponseEntity<ApiResponse<?>> refreshToken(@Valid RefreshTokenRequestDto refreshDto);
}
