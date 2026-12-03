package com.taskservice.multitenanttaskservice.repository.security;

import com.taskservice.multitenanttaskservice.entity.security.Role;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByIdAndIsDeletedFalse(Long id);
    
    List<Role> findByIsDeletedFalse();
    
    Set<Role> findByIdInAndIsDeletedFalse(Set<Long> roleIds);
    
    Optional<Role> findByRoleNameAndIsDeletedFalse(@NotBlank(message = "roleName is required! ") String roleName);
}
