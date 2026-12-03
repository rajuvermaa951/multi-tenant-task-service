package com.taskservice.multitenanttaskservice.controller.security;

import com.taskservice.multitenanttaskservice.dto.ApiResponse;
import com.taskservice.multitenanttaskservice.dto.role.AssignPermissionDto;
import com.taskservice.multitenanttaskservice.dto.role.AssignRoleDto;
import com.taskservice.multitenanttaskservice.dto.role.RoleDto;
import com.taskservice.multitenanttaskservice.service.security.RoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleController {
    
    private final RoleService roleService;
    
    @PostMapping()
    public ResponseEntity<ApiResponse<?>> createRole(
            @Valid @RequestBody RoleDto role) {
        return roleService.createRole(role);
    }
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updateRole(
            @PathVariable Long id,
            @Valid @RequestBody RoleDto role) {
        return roleService.updateRole(id,role);
    }
    
    @GetMapping()
    public ResponseEntity<ApiResponse<?>> getRoles() {
        return roleService.getRoles();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteRole(
            @PathVariable Long id
    ) {
        return roleService.deleteRole(id);
    }
    
    @PostMapping("/assignPermissions")
    public ResponseEntity<ApiResponse<?>> assignPermissions(
            @Valid @RequestBody AssignPermissionDto dto) {
        
        return roleService.assignPermissions(dto);
    }
    @PutMapping("/{userCode}/role")
    public ResponseEntity<ApiResponse<?>> assignRoleToUser(
            @PathVariable String userCode,
            @Valid @RequestBody AssignRoleDto dto) {
        
        return roleService.assignRoleToUser(userCode,dto);
    }

}
