package com.taskservice.multitenanttaskservice.service.dropdown;


import org.springframework.http.ResponseEntity;

public interface DropDownService {
    ResponseEntity<?> getUserTypeDropDown();
    
    ResponseEntity<?> getRolesDropDown();
}
