package com.taskservice.multitenanttaskservice.security.service;

import com.taskservice.multitenanttaskservice.entity.Users.User;
import com.taskservice.multitenanttaskservice.security.entity.RefreshToken;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public interface RefreshTokenService {
    String createRefreshToken(User user);
    
    RefreshToken findUserByRefreshToken(@NotNull(message = "refresh token is required")
    @NotBlank(message = "refresh token is required") String refreshToken);
}
