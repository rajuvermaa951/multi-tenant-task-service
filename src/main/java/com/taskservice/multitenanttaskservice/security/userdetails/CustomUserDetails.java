package com.taskservice.multitenanttaskservice.security.userdetails;

import com.taskservice.multitenanttaskservice.entity.Users.User;
import com.taskservice.multitenanttaskservice.entity.security.Permission;
import com.taskservice.multitenanttaskservice.entity.security.Role;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class CustomUserDetails implements UserDetails {
    
    private final User user;
    
    public CustomUserDetails(User user) {
        this.user = user;
    }
    
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        
        Set<Role> roles = user.getRoles();
        
        if (roles == null || roles.isEmpty()) {
            return Collections.emptyList();
        }
        
        Set<GrantedAuthority> rolePermissionList = new HashSet<>();
        for (Role role : roles) {
            rolePermissionList.add(new SimpleGrantedAuthority("ROLE_"+role.getRoleName()));
            for(Permission permission : role.getPermissions()) {
                rolePermissionList.add(new SimpleGrantedAuthority(permission.getPermissionName()));
            }
        }
        return rolePermissionList;
    }
    
    @Override
    public String getPassword() {
        return user.getPassword();
    }
    
    public String getUserCode()
    {
        return user.getUserCode();
    }
    
    public String getUserType()
    {
        return user.getUserType() != null ? user.getUserType().toString() : null;
    }
    
    public Long getTenantId(){
        return user.getTenant().getId();
    }
    
    public User getUser() {
        return user;
    }
    
    
    @Override
    public String getUsername() {
        return user.getEmail();
    }
    
}