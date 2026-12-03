package com.taskservice.multitenanttaskservice.repository.tenant;

import com.taskservice.multitenanttaskservice.entity.tenant.Tenant;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TenantRepository extends JpaRepository<Tenant,Long> {
    Optional<Tenant> findByCompanyEmailAndIsDeletedFalse(@NotBlank(message = "companyEmail is required") String companyEmail);
    
    Optional<Tenant> findByIdAndIsDeletedFalse(Long id);
    
    List<Tenant> findByIsDeletedFalse();
}
