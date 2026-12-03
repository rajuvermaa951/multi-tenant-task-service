package com.taskservice.multitenanttaskservice.entity.security;

import com.taskservice.multitenanttaskservice.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "permissions")
public class Permission extends BaseEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "permission_name")
    private String permissionName;
    
    @ManyToMany(mappedBy = "permissions")
    private Set<Role> roles=  new HashSet<>();
}
