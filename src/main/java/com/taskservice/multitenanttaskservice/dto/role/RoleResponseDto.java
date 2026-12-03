package com.taskservice.multitenanttaskservice.dto.role;

import com.taskservice.multitenanttaskservice.utils.Status;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class RoleResponseDto {
    private Long id;
    private String roleName;
    private Status status;
    Set<PermissionResponseDto> permissions;
}
