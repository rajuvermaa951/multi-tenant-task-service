package com.taskservice.multitenanttaskservice.dto.role;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class AssignRoleDto {
    @NotEmpty(message = "roleIds are required")
    Set<Long> roleIds;
}
