package com.taskservice.multitenanttaskservice.controller.tenant;

import com.taskservice.multitenanttaskservice.dto.ApiResponse;
import com.taskservice.multitenanttaskservice.dto.tenant.TenantDto;
import com.taskservice.multitenanttaskservice.service.tenant.TenantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/tenant")
@RequiredArgsConstructor
public class TenantController {
    private final TenantService tenantService;
    
    @PostMapping("/saveTenant")
    public ResponseEntity<ApiResponse<?>> saveTenant( @Valid @RequestBody TenantDto tenant) {
        return tenantService.saveTenant(tenant);
    }
    @PostMapping("/saveTenantAdditionalDetails")
    public ResponseEntity<ApiResponse<?>> saveTenantAdditionalDetails( @RequestBody TenantDto tenant) {
        return tenantService.saveTenantAdditionalDetails(tenant);
    }
    
    @GetMapping("/getTenantsForSuperAdmin")
    public ResponseEntity<ApiResponse<?>> getTenantsForSuperAdmin() {
        return tenantService.getTenantsForSuperAdmin();
    }
    @DeleteMapping("/deleteTenant/{id}")
    public ResponseEntity<ApiResponse<?>> deleteTenant(
            @PathVariable Long id
    ) {
        return tenantService.deleteTenant(id);
    }
    
    
}
