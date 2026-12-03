package com.taskservice.multitenanttaskservice.service.security;

import com.taskservice.multitenanttaskservice.auth.SecurityUserContext;
import com.taskservice.multitenanttaskservice.auth.UserContext;
import com.taskservice.multitenanttaskservice.dto.ApiResponse;
import com.taskservice.multitenanttaskservice.dto.CommonUtils;
import com.taskservice.multitenanttaskservice.dto.role.*;
import com.taskservice.multitenanttaskservice.entity.Users.User;
import com.taskservice.multitenanttaskservice.entity.security.Permission;
import com.taskservice.multitenanttaskservice.entity.security.Role;
import com.taskservice.multitenanttaskservice.exception.ResourceNotFoundException;
import com.taskservice.multitenanttaskservice.exception.RoleNotFoundException;
import com.taskservice.multitenanttaskservice.repository.UserRepository;
import com.taskservice.multitenanttaskservice.repository.security.PermissionRepository;
import com.taskservice.multitenanttaskservice.repository.security.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService{
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;
    
    @Override
    @PreAuthorize("hasAnyRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<?>> createRole(RoleDto dto) {
        UserContext userContext = SecurityUserContext.getCurrentUser();
        Optional<Role> existingRole = roleRepository.findByRoleNameAndIsDeletedFalse(
                dto.getRoleName());
        
        if(existingRole.isPresent())
        {
            return ApiResponse.generateFailedRes("role already exists with role name " + dto.getRoleName());
        }
        Role role = new Role();
        role.setRoleName(dto.getRoleName());
        role.setStatus(dto.getStatus());
        role.setIsDeleted(false);
        role.setCreatedAt(LocalDateTime.now());
        role.setCreatedBy(userContext.email());
        roleRepository.save(role);
        return ApiResponse.generateSuccessRes(null);
    }
    
    @Override
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<?>> updateRole(Long id, RoleDto dto) {
        Role role = roleRepository.findByIdAndIsDeletedFalse(id).orElseThrow(
                () -> new RoleNotFoundException("role not found with id : "+id)
        );
        
        UserContext userContext = SecurityUserContext.getCurrentUser();
        
        role.setRoleName(dto.getRoleName());
        role.setStatus(dto.getStatus());
        role.setUpdatedAt(LocalDateTime.now());
        role.setUpdatedBy(userContext.email());
        roleRepository.save(role);
        return ApiResponse.generateSuccessRes(null);
    }
    
    @Override
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'TENANT_ADMIN')")
    public ResponseEntity<ApiResponse<?>> getRoles() {
        
        List<Role> roles = roleRepository.findByIsDeletedFalse();
        if(CommonUtils.isNullOrEmpty(roles)) {
            return ApiResponse.generateSuccessRes(null);
        }
        
        List<RoleResponseDto> roleList = new ArrayList<>();
        for(Role role : roles){
            RoleResponseDto roleResponseDto = new RoleResponseDto();
            roleResponseDto.setId(role.getId());
            roleResponseDto.setRoleName(role.getRoleName());
            roleResponseDto.setStatus(role.getStatus());
            
            Set<PermissionResponseDto> permissionList = new HashSet<>();
            
            for(Permission rolePermission : role.getPermissions()){
                PermissionResponseDto permission = new PermissionResponseDto();
                permission.setId(rolePermission.getId());
                permission.setPermissionName(rolePermission.getPermissionName());
                permissionList.add(permission);
            }
            roleResponseDto.setPermissions(permissionList);
            roleList.add(roleResponseDto);
        }
        
        
        return ApiResponse.generateSuccessRes(roleList);
    }
    
    @Override
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<?>> deleteRole(Long id) {
        Role role = roleRepository.findByIdAndIsDeletedFalse(id).orElseThrow(
                () -> new RoleNotFoundException("role not found with id : "+id)
        );
        role.setIsDeleted(true);
        roleRepository.save(role);
        return ApiResponse.generateSuccessRes(null);
    }
    
    @Override
    @Transactional
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<?>> assignPermissions(AssignPermissionDto dto) {
        UserContext userContext = SecurityUserContext.getCurrentUser();
        
        Role role = roleRepository.findByIdAndIsDeletedFalse(dto.getRoleId())
                .orElseThrow(() -> new RoleNotFoundException("role not found with id : "+dto.getRoleId()));
        
        Set<Permission> permissions = permissionRepository.findByIdInAndIsDeletedFalse(dto.getPermissionIds());
        Set<Long> validIds = CommonUtils.extractIds(new ArrayList<>(permissions),Permission::getId);
        for(Long id : dto.getPermissionIds()) {
            if(!validIds.contains(id)) {
                return ApiResponse.generateFailedRes("permission not found with id : "+id);
            }
        }
        
        role.setPermissions(permissions);
        role.setUpdatedAt(LocalDateTime.now());
        role.setUpdatedBy(userContext.email());
        
        roleRepository.save(role);
        return ApiResponse.generateSuccessRes(null);
    }
    
    @Override
    @Transactional
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<?>> assignRoleToUser(String userCode, AssignRoleDto dto) {
        User user = userRepository.findByUserCode(userCode).orElseThrow(
                () -> new ResourceNotFoundException("user not found with code : "+userCode)
        );
        
        UserContext userContext = SecurityUserContext.getCurrentUser();
        Set<Role> roles = roleRepository.findByIdInAndIsDeletedFalse(dto.getRoleIds());
        Set<Long> validRoleIds = CommonUtils.extractIds(new ArrayList<>(roles),Role::getId);
        for(Long id : dto.getRoleIds()) {
            if(!validRoleIds.contains(id)) {
                return ApiResponse.generateFailedRes("role not found with id : "+id);
            }
        }
        
        user.setRoles(roles);
        user.setUpdatedAt(LocalDateTime.now());
        user.setUpdatedBy(userContext.email());
        userRepository.save(user);
        
        return ApiResponse.generateSuccessRes(null);
    }
}
