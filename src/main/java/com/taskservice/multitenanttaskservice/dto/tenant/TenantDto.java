package com.taskservice.multitenanttaskservice.dto.tenant;

import com.taskservice.multitenanttaskservice.utils.Status;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TenantDto {
    
    private Long id;
    
    @NotBlank(message = "tenantName is required")
    private String tenantName;
    
    @NotBlank(message = "companyName is required")
    private String companyName;
    
    @NotBlank(message = "companyCode is required")
    private String companyCode;
    
    @NotBlank(message = "companyEmail is required")
    private String companyEmail;
    
    private String companyPhone;
    
    private String industryType;
    
    private Status status;
    
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String country;
    
    private String zipCode;
    private String gstNumber;
    private String panNumber;
    private String website;
    
}
