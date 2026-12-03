package com.taskservice.multitenanttaskservice.service.dropdown;

import com.taskservice.multitenanttaskservice.auth.SecurityUserContext;
import com.taskservice.multitenanttaskservice.auth.UserContext;
import com.taskservice.multitenanttaskservice.dto.ApiResponse;
import com.taskservice.multitenanttaskservice.dto.enums.UserType;
import com.taskservice.multitenanttaskservice.entity.security.Role;
import com.taskservice.multitenanttaskservice.repository.security.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class DropDownServiceImpl implements DropDownService {
    
    private final RoleRepository roleRepository;
    
    @Override
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'TENANT_ADMIN')")
    public ResponseEntity<?> getUserTypeDropDown() {
        UserContext userContext = SecurityUserContext.getCurrentUser();
        
        String loggedInUserType = userContext.userType();
        
        List<Map<String,String>> dropDownList = new ArrayList<>();
        Map<String,String> validUserType = Map.ofEntries(
                Map.entry("SA", "Super Admin"),
                Map.entry("TA",  "Tenant Admin"),
                Map.entry("TM",  "Tenant Manager"),
                Map.entry("TL",   "Team Lead"),
                Map.entry("MANAGER", "Manager"),
                Map.entry("EMPLOYEE","Employee"),
                Map.entry("HR",    "Human Resources"),
               Map.entry( "FINANCE", "Finance"),
                Map.entry("ACCOUNTANT", "Accountant"),
                Map.entry("STAFF",       "General Staff"),
                Map.entry("INTERN","Intern")
        );
        
        
        for(Map.Entry<String,String>  entry: validUserType.entrySet()) {
            
            String userType = entry.getKey();
            // Only SA can create another SA
            if (!UserType.SA.toString().equals(loggedInUserType)
                    && UserType.SA.toString().equals(userType)) {
                continue;
            }
            
            // Only SA can create TA
            if (!UserType.SA.toString().equals(loggedInUserType)
                    && UserType.TA.toString().equals(userType)) {
                continue;
            }
            
            Map<String,String> map = new HashMap<>();
            map.put("optionLabel", entry.getValue());
            map.put("optionValue", entry.getKey());
            
            dropDownList.add(map);
        }
        return ApiResponse.generateSuccessRes(dropDownList);
    }
    
    @Override
    public ResponseEntity<?> getRolesDropDown() {
        UserContext userContext = SecurityUserContext.getCurrentUser();
        String loggedInUserType = userContext.userType();
        
        List<Role> roles = roleRepository.findByIsDeletedFalse();
        
        List<Map<String, Object>> dropDownList = new ArrayList<>();
        
        for(Role role: roles) {
            if(!UserType.SA.toString().equals(loggedInUserType)
            && "SUPER_ADMIN".equals(role.getRoleName())) continue;
            
            if(!UserType.SA.toString().equals(loggedInUserType)
            && "TENANT_ADMIN".equals(role.getRoleName())) continue;
            
            
            Map<String,Object> map = new HashMap<>();
            map.put("optionLabel",role.getRoleName());
            map.put("optionValue",role.getId());
            dropDownList.add(map);
        }
        return ApiResponse.generateSuccessRes(dropDownList);
    }
}
