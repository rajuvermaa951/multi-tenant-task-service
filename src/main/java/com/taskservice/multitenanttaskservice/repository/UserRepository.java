package com.taskservice.multitenanttaskservice.repository;

import com.taskservice.multitenanttaskservice.entity.Users.User;
import com.taskservice.multitenanttaskservice.entity.tenant.Tenant;
import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    @EntityGraph(attributePaths = {"roles"})
    Optional<User> findByEmail(@NonNull String email);
    
    @EntityGraph(attributePaths = {"roles"})
    Optional<User> findByUserCode(@NonNull String userId);
    
    List<User> findByTenantId(Long tenantId);
    
    @Query("""
            SELECT DISTINCT u FROM User u
            LEFT JOIN FETCH u.roles r
            LEFT JOIN FETCH r.permissions p
            WHERE u.userCode = :userCode
            AND u.isDeleted = false
            """)
    Optional<User> findUserForAuthentication(@Param("userCode") @NonNull String userCode);
    
    Optional<User> findByEmailAndTenant(String email, Tenant tenantId);
    
    Optional<User> findByEmailAndTenantAndIsDeletedFalse(String email, Tenant tenant);
    
    List<User> findByTenantIdAndIsDeletedFalse(Long tenantId);
    
    Optional<User> findByIdAndTenantAndIsDeletedFalse(Long id, Tenant tenant);
    
    Optional<User> findByEmailAndIsDeletedFalse(@NonNull String email);
    
    Optional<User> findByIdAndIsDeletedFalse(Long id);
    git
    Optional<User> findByUserCodeAndTenant(String userId, Tenant tenant);
}
