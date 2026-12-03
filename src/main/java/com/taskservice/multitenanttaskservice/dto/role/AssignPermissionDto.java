package com.taskservice.multitenanttaskservice.dto.role;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class AssignPermissionDto {
    
    @NotNull(message = "roleId is required")
    private Long roleId;
    
    @NotEmpty(message = "permissionIds are required")
    private Set<Long> permissionIds;
}
