package com.taskservice.multitenanttaskservice.controller.user;

import com.taskservice.multitenanttaskservice.dto.ApiResponse;
import com.taskservice.multitenanttaskservice.dto.user.TenantUserDto;
import com.taskservice.multitenanttaskservice.security.service.UsersService;
import com.taskservice.multitenanttaskservice.security.userdetails.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UsersService usersService;
    
    @PostMapping("/createTenantUser")
    public ResponseEntity<ApiResponse<?>> createTenantUser(
          @Valid @RequestBody TenantUserDto dto
    )
    {
    return usersService.createTenantUser(dto);
    }
      @PutMapping("/updateTenantUser/{id}")
    public ResponseEntity<ApiResponse<?>> updateTenantUser(
          @Valid @RequestBody TenantUserDto dto,
              @PathVariable Long id
    )
    {
    return usersService.updateTenantUser(id,dto);
    }
    
    @DeleteMapping("/deleteTenantUser/{id}")
    public ResponseEntity<ApiResponse<?>> deleteTenantUser(
            @PathVariable Long id,@RequestBody TenantUserDto dto
    ) {
        return usersService.deleteTenantUser(id,dto);
    }
    
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<?>> me(@AuthenticationPrincipal CustomUserDetails userDetails) {
        return usersService.getMyInformation(userDetails);
    }
    @GetMapping()
    public ResponseEntity<ApiResponse<?>> getUsers(
            @RequestParam(required = false) Long tenantId
    ) {
        TenantUserDto dto = new TenantUserDto();
        dto.setTenantId(tenantId);
        return usersService.getTenantUsers(dto);
    }
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> getUser(@PathVariable Long id) {
        return usersService.getUser(id);
    }
    @GetMapping("getUserId")
    public ResponseEntity<ApiResponse<?>> getUsersById(
            @RequestParam(required = false) Long tenantId
    ) {
        TenantUserDto dto = new TenantUserDto();
        dto.setTenantId(tenantId);
        return usersService.getTenantUsers(dto);
    }
}
