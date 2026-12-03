package com.taskservice.multitenanttaskservice.dto.role;

import com.taskservice.multitenanttaskservice.utils.Status;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PermissionResponseDto {
    private Long id;
    private String permissionName;
    private Status status;
    
    
}
