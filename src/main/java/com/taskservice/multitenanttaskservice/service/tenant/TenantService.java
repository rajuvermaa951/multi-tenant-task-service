package com.taskservice.multitenanttaskservice.service.tenant;

import com.taskservice.multitenanttaskservice.dto.ApiResponse;
import com.taskservice.multitenanttaskservice.dto.tenant.TenantDto;
import org.springframework.http.ResponseEntity;

public interface TenantService {
    ResponseEntity<ApiResponse<?>> saveTenant(TenantDto tenant);
    
    ResponseEntity<ApiResponse<?>> saveTenantAdditionalDetails(TenantDto tenant);
    
    ResponseEntity<ApiResponse<?>> getTenantsForSuperAdmin();
    
    ResponseEntity<ApiResponse<?>> deleteTenant(Long id);
}
