package com.taskservice.multitenanttaskservice.repository;

import com.taskservice.multitenanttaskservice.entity.Task;
import com.taskservice.multitenanttaskservice.entity.tenant.Tenant;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task,Long> {
    Optional<Task> findByTaskName(String taskName);

    boolean existsById(String taskId);
    
    Optional<Task> findByIdAndTenant(Long id, Tenant tenantId);
    
    Optional<Task> findByTaskNameAndTenant(@NotBlank(message = "task name is required") String taskName, Tenant tenantId);
    
    Optional<Task> findByTaskNameAndTenantAndIsDeletedFalse(
            @NotBlank(message = "task name is required") String taskName, Tenant tenant);
    
    Optional<Task> findByIdAndTenantAndIsDeletedFalse(Long id, Tenant tenant);
    
    List<Task> findByTenant(Tenant tenant);
}
