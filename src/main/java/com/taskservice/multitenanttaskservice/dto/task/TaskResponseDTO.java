package com.taskservice.multitenanttaskservice.dto.task;

import com.taskservice.multitenanttaskservice.dto.enums.Priority;
import com.taskservice.multitenanttaskservice.dto.enums.TaskStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class TaskResponseDTO {
    private Long id;
    private Priority priority;
    private String taskName;
    private TaskStatus status;
    private String createdBy;
    private LocalDateTime createdAt;
}
