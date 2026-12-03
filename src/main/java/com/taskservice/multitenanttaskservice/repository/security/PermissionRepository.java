package com.taskservice.multitenanttaskservice.repository.security;

import com.taskservice.multitenanttaskservice.entity.security.Permission;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {
    Set<Permission> findByIdInAndIsDeletedFalse(
            @NotEmpty(message = "permissionIds are required") Set<Long> permissionIds);
    
    List<Permission> findByIsDeletedFalse();
    
    Optional<Permission> findByIdAndIsDeletedFalse(Long id);
    
    Optional<Permission> findByPermissionNameAndIsDeletedFalse(@NotBlank(message = "permissionName is required") String permissionName);
}
