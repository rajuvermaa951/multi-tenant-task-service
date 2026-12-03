package com.taskservice.multitenanttaskservice.service.security;

import com.taskservice.multitenanttaskservice.dto.ApiResponse;
import com.taskservice.multitenanttaskservice.dto.security.PermissionDto;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;

public interface PermissionService {
    ResponseEntity<ApiResponse<?>> createPermission(PermissionDto permission);
    
    ResponseEntity<ApiResponse<?>> getPermissions();
    
    ResponseEntity<ApiResponse<?>> updatePermission(Long id, @Valid PermissionDto permission);
    
    ResponseEntity<ApiResponse<?>> deletePermission(Long id);
}
