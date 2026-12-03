package com.taskservice.multitenanttaskservice.dto.role;

import com.taskservice.multitenanttaskservice.utils.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RoleDto {
    
    @NotBlank(message = "roleName is required! ")
    private String roleName;
    
    @NotNull(message = "status is required")
    private Status status;
}
