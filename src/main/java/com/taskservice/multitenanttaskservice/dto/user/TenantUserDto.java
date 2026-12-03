package com.taskservice.multitenanttaskservice.dto.user;

import com.taskservice.multitenanttaskservice.dto.enums.UserType;
import com.taskservice.multitenanttaskservice.utils.Status;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class TenantUserDto {
    private Long id;
    
    @NotBlank(message = "name is required")
    private String name;
    
    @NotBlank(message = "email is required")
    @Email(message = "invalid email format")
    private String email;
    
    @NotBlank(message = "mobile is required")
    private String mobile;
    
    @NotNull(message = "status is required")
    private Status status;
    
    @NotNull(message = "userType is required")
    private UserType userType;
    
    private Set<Long> roleIds;
    
    private Long tenantId;
   
    
}
