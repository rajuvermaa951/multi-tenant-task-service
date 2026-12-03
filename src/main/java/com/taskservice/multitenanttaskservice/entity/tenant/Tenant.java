package com.taskservice.multitenanttaskservice.entity.tenant;

import com.taskservice.multitenanttaskservice.entity.BaseEntity;
import com.taskservice.multitenanttaskservice.entity.Task;
import com.taskservice.multitenanttaskservice.entity.Users.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@Table(name = "tenants")
public class Tenant extends BaseEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name ="name" , nullable = false)
    private String name;
    
    @Column(name = "company_name")
    private String companyName;
    
    @Column(name = "company_code")
    private String companyCode;
    
    @Column(name = "company_email")
    private String companyEmail;
    
    @Column(name = "company_phone")
    private String companyPhone;
    
    @Column(name = "industry_type")
    private String industryType;
    
    @Column(name = "address_line_1")
    private String addressLine1;
    
    @Column(name = "address_line_2")
    private String addressLine2;
    
    @Column(name = "city")
    private String city;
    
    @Column(name = "state")
    private String state;
    
    @Column(name = "country")
    private String country;
    
    @Column(name = "zip_code")
    private String zipCode;
    
    @Column(name = "gst_number")
    private String gstNumber;
    
    @Column(name = "pan_number")
    private String panNumber;
    
    @Column(name = "website")
    private String website;
    
    @OneToMany(mappedBy = "tenant")
    private List<User> users = new ArrayList<>();
    
    @OneToMany
    private List<Task> tasks = new ArrayList<>();
}
