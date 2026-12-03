package com.taskservice.multitenanttaskservice.dto.user;

import com.taskservice.multitenanttaskservice.dto.role.RoleResponseDto;
import com.taskservice.multitenanttaskservice.utils.Status;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class UserResponseDto {
    private Long id;
    private String userName;
    private String email;
    private String mobile;
    private Set<RoleResponseDto> roles;
    private String userCode;
    private Long tenantId;
    private Status status;
}
