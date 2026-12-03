package com.taskservice.multitenanttaskservice.dto;

import com.taskservice.multitenanttaskservice.dto.enums.Priority;
import com.taskservice.multitenanttaskservice.utils.Status;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TaskDto {
    private Long id;
    private Long taskId;
    private String userId;
    
    @NotBlank(message = "task name is required")
    private String taskName;
    private Status status;
    private Priority priority;
    

}
