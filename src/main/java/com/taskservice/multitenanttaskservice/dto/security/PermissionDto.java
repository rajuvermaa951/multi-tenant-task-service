package com.taskservice.multitenanttaskservice.dto.security;

import com.taskservice.multitenanttaskservice.utils.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PermissionDto {
    @NotBlank(message = "permissionName is required")
    private String permissionName;
    
    @NotNull(message = "status is required")
    private Status status;
    
}
