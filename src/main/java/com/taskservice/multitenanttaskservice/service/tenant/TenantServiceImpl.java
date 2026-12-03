package com.taskservice.multitenanttaskservice.service.tenant;

import com.taskservice.multitenanttaskservice.auth.SecurityUserContext;
import com.taskservice.multitenanttaskservice.auth.UserContext;
import com.taskservice.multitenanttaskservice.dto.ApiResponse;
import com.taskservice.multitenanttaskservice.dto.tenant.TenantDto;
import com.taskservice.multitenanttaskservice.entity.tenant.Tenant;
import com.taskservice.multitenanttaskservice.exception.ResourceNotFoundException;
import com.taskservice.multitenanttaskservice.repository.tenant.TenantRepository;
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
public class TenantServiceImpl implements TenantService {
    
    private final TenantRepository tenantRepository;
    @Override
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<?>> saveTenant( TenantDto dto) {
        
        Tenant tenant;
        if(dto.getId() == null) {
        Optional<Tenant> existingTenant = tenantRepository.findByCompanyEmailAndIsDeletedFalse(dto.getCompanyEmail());
        if(existingTenant.isPresent()) {
            return ApiResponse.generateFailedRes("tenant already exists with email");
        }
            tenant = new Tenant();
            tenant.setCreatedAt(LocalDateTime.now());
            tenant.setCreatedBy("Raju Verma");
            tenant.setIsDeleted(false);
        }
        else {
            tenant =  tenantRepository.findById(dto.getId()).orElseThrow(
                    () ->  new ResourceNotFoundException("tenant not found with id " + dto.getId())
            );
            tenant.setUpdatedAt(LocalDateTime.now());
            tenant.setUpdatedBy("Raju Verma");
           
        }
      
        tenant.setName(dto.getTenantName());
        tenant.setCompanyName(dto.getCompanyName());
        tenant.setCompanyPhone(dto.getCompanyPhone());
        tenant.setCompanyEmail(dto.getCompanyEmail());
        tenant.setCompanyCode(dto.getCompanyCode());
        tenant.setCountry(dto.getCountry());
        tenant.setIndustryType(dto.getIndustryType());
        tenant.setStatus(dto.getStatus());
        
    
        
        tenantRepository.save(tenant);
        return ApiResponse.generateSuccessRes(null);
    }
    
    @Override
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<?>> saveTenantAdditionalDetails(TenantDto dto) {
        if(dto.getId() == null) {
            return ApiResponse.generateFailedRes("tenantId is required");
        }
        
        Tenant tenant = tenantRepository.findById(dto.getId()).orElseThrow(
                () -> new ResourceNotFoundException("tenant not found with Id : "+dto.getId())
        );
        
        tenant.setAddressLine1(dto.getAddressLine1());
        tenant.setAddressLine2(dto.getAddressLine2());
        tenant.setCity(dto.getCity());
        tenant.setState(dto.getState());
        tenant.setZipCode(dto.getZipCode());
        tenant.setGstNumber(dto.getGstNumber());
        tenant.setPanNumber(dto.getPanNumber());
        tenant.setWebsite(dto.getWebsite());
        
        tenantRepository.save(tenant);
        
        return ApiResponse.generateSuccessRes(null);
    }
    
    @Override
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<?>> getTenantsForSuperAdmin() {
        List<Tenant> tenantList = tenantRepository.findByIsDeletedFalse();
        if(tenantList.isEmpty()) {
            return ApiResponse.generateSuccessRes(null);
        }
        List<TenantDto> responseList = new ArrayList<>();
        for(Tenant tenant : tenantList) {
            TenantDto tenantDto = new TenantDto();
            tenantDto.setId(tenant.getId());
            tenantDto.setTenantName(tenant.getName());
            tenantDto.setCompanyName(tenant.getCompanyName());
            tenantDto.setCompanyPhone(tenant.getCompanyPhone());
            tenantDto.setCompanyEmail(tenant.getCompanyEmail());
            tenantDto.setCompanyCode(tenant.getCompanyCode());
            tenantDto.setCountry(tenant.getCountry());
            tenantDto.setIndustryType(tenant.getIndustryType());
            tenantDto.setCity(tenant.getCity());
            tenantDto.setAddressLine1(tenant.getAddressLine1());
            tenantDto.setAddressLine2(tenant.getAddressLine2());
            tenantDto.setGstNumber(tenant.getGstNumber());
            tenantDto.setPanNumber(tenant.getPanNumber());
            tenantDto.setWebsite(tenant.getWebsite());
            tenantDto.setState(tenant.getState());
            tenantDto.setZipCode(tenant.getZipCode());
            tenantDto.setStatus(tenant.getStatus());
            responseList.add(tenantDto);
        }
        return ApiResponse.generateSuccessRes(responseList);
    }
    
    @Override
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<?>> deleteTenant(Long id) {
        Tenant tenant = tenantRepository.findByIdAndIsDeletedFalse(id).orElseThrow(
                ()-> new ResourceNotFoundException("tenant not found with id "+id)
        );
        
        UserContext userContext = SecurityUserContext.getCurrentUser();
        tenant.setDeletedAt(LocalDateTime.now());
        tenant.setDeletedBy(userContext.email());
        tenant.setIsDeleted(true);
        tenantRepository.save(tenant);
        return ApiResponse.generateSuccessRes(null);
    }
}
