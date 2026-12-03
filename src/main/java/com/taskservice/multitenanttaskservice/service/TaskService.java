package com.taskservice.multitenanttaskservice.service;

import com.taskservice.multitenanttaskservice.dto.ApiResponse;
import com.taskservice.multitenanttaskservice.dto.TaskDto;
import org.springframework.http.ResponseEntity;

public interface TaskService {
    ResponseEntity<ApiResponse<?>> saveTask(TaskDto dto);

    ResponseEntity<ApiResponse<?>> assignTask(TaskDto dto);
    
    ResponseEntity<ApiResponse<?>> testing(String userId, TaskDto dto);
    
    ResponseEntity<ApiResponse<?>> getTasks();
}
