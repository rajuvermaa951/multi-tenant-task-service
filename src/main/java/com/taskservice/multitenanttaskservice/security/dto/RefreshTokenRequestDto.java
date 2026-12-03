package com.taskservice.multitenanttaskservice.security.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RefreshTokenRequestDto {
    @NotNull(message = "refresh token is required")
    @NotBlank(message = "refresh token is required")
    private String refreshToken;
}
