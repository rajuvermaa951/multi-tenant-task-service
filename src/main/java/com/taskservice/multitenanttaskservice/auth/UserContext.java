package com.taskservice.multitenanttaskservice.auth;

public record UserContext(
        String userId,
        String email,
        String userType,
        Long tenantId) {
}