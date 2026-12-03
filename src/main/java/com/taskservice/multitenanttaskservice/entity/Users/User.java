package com.taskservice.multitenanttaskservice.entity.Users;

import com.taskservice.multitenanttaskservice.dto.enums.UserType;
import com.taskservice.multitenanttaskservice.entity.BaseEntity;
import com.taskservice.multitenanttaskservice.entity.security.Role;
import com.taskservice.multitenanttaskservice.entity.tenant.Tenant;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@Table(name = "users")
public class User extends BaseEntity
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "name")
    private String name;
    
    @Column(name = "user_type")
    @Enumerated(EnumType.STRING)
    private UserType userType;
    
    @Column(name = "user_code")
    private String userCode;
    
    @Column(name = "password",nullable = false)
    private String password;
    
    @Column(name = "email", unique = true, nullable = false)
    private String email;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id",nullable = false)
    private Tenant tenant;
    
    @ManyToMany
    @JoinTable(
            name = "user_roles",
            joinColumns =  @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();
    
    @Column(name = "mobile")
    private String mobile;
}
