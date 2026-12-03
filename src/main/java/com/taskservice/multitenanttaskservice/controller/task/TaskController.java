package com.taskservice.multitenanttaskservice.controller.task;

import com.taskservice.multitenanttaskservice.dto.ApiResponse;
import com.taskservice.multitenanttaskservice.dto.TaskDto;
import com.taskservice.multitenanttaskservice.security.userdetails.CustomUserDetails;
import com.taskservice.multitenanttaskservice.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/task")
@RequiredArgsConstructor
public class TaskController {
    
    private final TaskService taskService;

    @PostMapping
    public ResponseEntity<ApiResponse<?>> saveTask(@Valid @RequestBody TaskDto dto)
    {
        return taskService.saveTask(dto);
    }
    @GetMapping
    public ResponseEntity<ApiResponse<?>> saveTask()
    {
        return taskService.getTasks();
    }

    @PostMapping("/assignTask")
    public ResponseEntity<ApiResponse<?>> assignTask(@RequestBody TaskDto dto)
    {
        return taskService.assignTask(dto);
    }


    @PostMapping("/testing")
    public ResponseEntity<ApiResponse<?>> testing(@RequestBody TaskDto dto,
            @AuthenticationPrincipal CustomUserDetails principal)
    {
        String userId = principal.getUserCode();
        return taskService.testing(userId,dto);
    }


}
