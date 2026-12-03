package com.taskservice.multitenanttaskservice.controller.dropdown;

import com.taskservice.multitenanttaskservice.service.dropdown.DropDownService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/dropdown")
@RequiredArgsConstructor
public class DropDownController {
    private final DropDownService dropDownService;
    
    
    @GetMapping("/getUserTypeDropDown")
    public ResponseEntity<?> getUserTypeDropDown(){
        return dropDownService.getUserTypeDropDown();
    }
    @GetMapping("/getRolesDropDown")
    public ResponseEntity<?> getRolesDropDown(){
        return dropDownService.getRolesDropDown();
    }
}
