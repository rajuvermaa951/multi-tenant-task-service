package com.taskservice.multitenanttaskservice.controller.security;

import com.taskservice.multitenanttaskservice.dto.ApiResponse;
import com.taskservice.multitenanttaskservice.dto.security.PermissionDto;
import com.taskservice.multitenanttaskservice.service.security.PermissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/security/permissions")
@RequiredArgsConstructor
public class PermissionController {
    
    private final PermissionService permissionService;
    @PostMapping()
    public ResponseEntity<ApiResponse<?>> createPermission(@Valid @RequestBody PermissionDto permission) {
        return permissionService.createPermission(permission);
    }
    
    @GetMapping()
    public ResponseEntity<ApiResponse<?>> getPermissions() {
        return permissionService.getPermissions();
    }
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updatePermission(
            @PathVariable Long id ,
            @Valid @RequestBody PermissionDto permission) {
        return permissionService.updatePermission(id,permission);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deletePermission(
            @PathVariable Long id ) {
        return permissionService.deletePermission(id);
    }
}
