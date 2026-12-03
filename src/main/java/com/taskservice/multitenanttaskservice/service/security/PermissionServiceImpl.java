package com.taskservice.multitenanttaskservice.service.security;

import com.taskservice.multitenanttaskservice.auth.SecurityUserContext;
import com.taskservice.multitenanttaskservice.auth.UserContext;
import com.taskservice.multitenanttaskservice.dto.ApiResponse;
import com.taskservice.multitenanttaskservice.dto.CommonUtils;
import com.taskservice.multitenanttaskservice.dto.role.PermissionResponseDto;
import com.taskservice.multitenanttaskservice.dto.security.PermissionDto;
import com.taskservice.multitenanttaskservice.entity.security.Permission;
import com.taskservice.multitenanttaskservice.exception.ResourceNotFoundException;
import com.taskservice.multitenanttaskservice.repository.security.PermissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {
    private final PermissionRepository permissionRepository;
    
    @Override
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<?>> createPermission(PermissionDto permission) {
        
        UserContext userContext = SecurityUserContext.getCurrentUser();
        
        String permissionName = permission.getPermissionName()
                .trim()
                .toUpperCase();
        
        Optional<Permission> existingPermission =
                permissionRepository.findByPermissionNameAndIsDeletedFalse(
                        permissionName
                );
        
        if (existingPermission.isPresent()) {
            
            return ApiResponse.generateFailedRes(
                    "Permission already exists with permissionName "
                            + permissionName
            );
        }
        
        Permission permissionEntity = new Permission();
        
        permissionEntity.setPermissionName(permissionName);
        permissionEntity.setCreatedAt(LocalDateTime.now());
        permissionEntity.setIsDeleted(false);
        permissionEntity.setStatus(permission.getStatus());
        permissionEntity.setCreatedBy(userContext.email());
        
        permissionRepository.save(permissionEntity);
        
        return ApiResponse.generateSuccessRes(null);
    }
    @Override
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<?>> getPermissions() {
        List<Permission> permissions = permissionRepository.findByIsDeletedFalse();
        if(CommonUtils.isNullOrEmpty(permissions)) {
            return ApiResponse.generateSuccessRes(null);
        }
        List<PermissionResponseDto> permissionList = new ArrayList<>();
        for (Permission permission : permissions) {
            PermissionResponseDto permissionResponseDto = new PermissionResponseDto();
            permissionResponseDto.setId(permission.getId());
            permissionResponseDto.setPermissionName(permission.getPermissionName());
            permissionResponseDto.setStatus(permission.getStatus());
            permissionList.add(permissionResponseDto);
        }
        return ApiResponse.generateSuccessRes(permissionList);
    }
    
    @Override
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<?>> updatePermission(Long id, PermissionDto permission) {
        Permission permissionEntity = permissionRepository.findByIdAndIsDeletedFalse(id).orElseThrow(
                () -> new ResourceNotFoundException("Permission not found with id: " + id));
        UserContext userContext = SecurityUserContext.getCurrentUser();
        permissionEntity.setPermissionName(permission.getPermissionName());
        permissionEntity.setUpdatedAt(LocalDateTime.now());
        permissionEntity.setUpdatedBy(userContext.email());
        permissionEntity.setStatus(permission.getStatus());
        
        permissionRepository.save(permissionEntity);
        return ApiResponse.generateSuccessRes(null);
    }
    
    @Override
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<?>> deletePermission(Long id) {
        Permission permissionEntity = permissionRepository.findByIdAndIsDeletedFalse(id).orElseThrow(
                () -> new ResourceNotFoundException("Permission not found with id: " + id)
        );
        UserContext userContext = SecurityUserContext.getCurrentUser();
        permissionEntity.setIsDeleted(true);
        permissionEntity.setDeletedAt(LocalDateTime.now());
        permissionEntity.setDeletedBy(userContext.email());
        
        permissionRepository.save(permissionEntity);
        
        return ApiResponse.generateSuccessRes(null);
    }
}
