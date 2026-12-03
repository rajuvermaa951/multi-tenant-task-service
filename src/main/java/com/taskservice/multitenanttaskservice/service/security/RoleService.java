package com.taskservice.multitenanttaskservice.service.security;

import com.taskservice.multitenanttaskservice.dto.ApiResponse;
import com.taskservice.multitenanttaskservice.dto.role.AssignPermissionDto;
import com.taskservice.multitenanttaskservice.dto.role.AssignRoleDto;
import com.taskservice.multitenanttaskservice.dto.role.RoleDto;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;

public interface RoleService {
    ResponseEntity<ApiResponse<?>> createRole(@Valid RoleDto role);
    
    ResponseEntity<ApiResponse<?>> updateRole(Long id, @Valid RoleDto role);
    
    ResponseEntity<ApiResponse<?>> getRoles();
    
    ResponseEntity<ApiResponse<?>> assignPermissions(@Valid AssignPermissionDto dto);
    
    ResponseEntity<ApiResponse<?>> deleteRole(Long id);
    
    ResponseEntity<ApiResponse<?>> assignRoleToUser(String userId, @Valid AssignRoleDto dto);
}
