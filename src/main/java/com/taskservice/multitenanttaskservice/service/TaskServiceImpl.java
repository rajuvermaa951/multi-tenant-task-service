package com.taskservice.multitenanttaskservice.service;

import com.taskservice.multitenanttaskservice.auth.SecurityUserContext;
import com.taskservice.multitenanttaskservice.auth.UserContext;
import com.taskservice.multitenanttaskservice.dto.ApiResponse;
import com.taskservice.multitenanttaskservice.dto.CommonUtils;
import com.taskservice.multitenanttaskservice.dto.TaskDto;
import com.taskservice.multitenanttaskservice.dto.enums.Priority;
import com.taskservice.multitenanttaskservice.dto.enums.TaskStatus;
import com.taskservice.multitenanttaskservice.dto.task.TaskResponseDTO;
import com.taskservice.multitenanttaskservice.entity.AssignedTask;
import com.taskservice.multitenanttaskservice.entity.Task;
import com.taskservice.multitenanttaskservice.entity.Users.User;
import com.taskservice.multitenanttaskservice.entity.tenant.Tenant;
import com.taskservice.multitenanttaskservice.exception.ResourceNotFoundException;
import com.taskservice.multitenanttaskservice.repository.AssignedTaskRepository;
import com.taskservice.multitenanttaskservice.repository.TaskRepository;
import com.taskservice.multitenanttaskservice.repository.UserRepository;
import com.taskservice.multitenanttaskservice.repository.tenant.TenantRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService{
    
    private final TaskRepository taskRepository;
    
    
    private final AssignedTaskRepository assignedTaskRepository;
    
    private final UserRepository userRepository;
    
    private final TenantRepository tenantRepository;
    
    
    @PreAuthorize("hasAuthority('CREATE_TASK')")
    @Override
    public ResponseEntity<ApiResponse<?>> saveTask(TaskDto dto) {
        
        UserContext user = SecurityUserContext.getCurrentUser();
        String email = user.email();
        Long tenantId = user.tenantId();
        
      
        Tenant tenant = tenantRepository.findById(tenantId).orElseThrow(
                () -> new ResourceNotFoundException("Tenant not found"));
        
        User currentUser = userRepository.findByEmailAndTenant(email,tenant)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        
        Task task;
        if (dto.getId() == null) {
            Optional<Task> existingTask =
                    taskRepository.findByTaskNameAndTenantAndIsDeletedFalse(dto.getTaskName(),tenant);
            if(existingTask.isPresent()){
                return ApiResponse.generateFailedRes("Task already exists");
            }
            task = new Task();
            task.setCreatedAt(LocalDateTime.now());
            task.setCreatedBy(currentUser);
            task.setStatus(TaskStatus.CREATED);
            task.setIsDeleted(false);
            task.setTenant(tenant);

        }
        else {
            
            Optional<Task> existingTask =
                    taskRepository.findByTaskNameAndTenantAndIsDeletedFalse(
                            dto.getTaskName(), tenant
                    );
            
            if (existingTask.isPresent() &&
                    !existingTask.get().getId().equals(dto.getId())) {
                return ApiResponse.generateFailedRes("Task already exists");
            }
                task =  taskRepository.findByIdAndTenantAndIsDeletedFalse(dto.getId(),tenant).orElseThrow(
                        ()-> new ResourceNotFoundException("Task not found with id: " + dto.getId())
                );
            
            task.setUpdatedAt(LocalDateTime.now());
            task.setUpdatedBy(email);
        }
        task.setTaskName(dto.getTaskName());
        task.setPriority(dto.getPriority() == null ? Priority.NORMAL : dto.getPriority());

        taskRepository.save(task);
        return ApiResponse.generateSuccessRes(null);

    }
    
    @Override
    @PreAuthorize("hasAuthority('READ_TASK')")
    public ResponseEntity<ApiResponse<?>> getTasks() {
        UserContext user = SecurityUserContext.getCurrentUser();
        Long tenantId = user.tenantId();
        
        Tenant tenant = tenantRepository.findById(tenantId).orElseThrow(
                () -> new ResourceNotFoundException("Tenant not found")
        );
        List<Task> tasks = taskRepository.findByTenant(tenant);
        if(CommonUtils.isNullOrEmpty(tasks)){
            return ApiResponse.generateSuccessRes(null);
        }
        List<TaskResponseDTO> responseList = new ArrayList<>();
        for(Task task : tasks){
            TaskResponseDTO taskResponseDTO = new TaskResponseDTO();
            taskResponseDTO.setId(task.getId());
            taskResponseDTO.setTaskName(task.getTaskName());
            taskResponseDTO.setPriority(task.getPriority());
            taskResponseDTO.setStatus(task.getStatus());
            taskResponseDTO.setCreatedAt(task.getCreatedAt());
            taskResponseDTO.setCreatedBy(task.getCreatedBy() != null ?
                    task.getCreatedBy().getName() : "");
            
            responseList.add(taskResponseDTO);
            
        }
        return ApiResponse.generateSuccessRes(responseList);
    }
    
    
    @Override
    @Transactional
    @PreAuthorize("hasAuthority('ASSIGN_TASK')")
    public ResponseEntity<ApiResponse<?>> assignTask(TaskDto dto) {
        
        if (dto.getTaskId() == null) {
            return ApiResponse.generateFailedRes("Task ID is required");
        }
        
        if (CommonUtils.isNullOrBlank(dto.getUserId())) {
            return ApiResponse.generateFailedRes("User ID is required");
        }
        
        UserContext context = SecurityUserContext.getCurrentUser();
        
        Long tenantId = context.tenantId();
        
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Tenant not found"));
        
        // Verify task belongs to authenticated tenant
        Task task = taskRepository
                .findByIdAndTenantAndIsDeletedFalse(dto.getTaskId(), tenant)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found"));
        
        // Verify target user belongs to authenticated tenant
        User targetUser = userRepository
                .findByUserCodeAndTenant(dto.getUserId(), tenant)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
        
        // Prevent duplicate assignment
        if (assignedTaskRepository.existsByTaskIdAndUserId(
                task.getId(), targetUser.getUserCode())) {
            
            return ApiResponse.generateFailedRes(
                    "Task is already assigned to user");
        }
        
        AssignedTask assignedTask = new AssignedTask();
        
        assignedTask.setTaskId(task.getId());
        assignedTask.setUserId(targetUser.getUserCode());
        assignedTask.setAssignedTo(targetUser.getUserCode());
        assignedTask.setAssignedAt(new Date());
        assignedTask.setStatus(TaskStatus.ASSIGNED);
        
        assignedTaskRepository.save(assignedTask);
        
        return ApiResponse.generateSuccessRes(null);
    }
    @PreAuthorize("@taskAuthorization.canUpdateTask(" +
            "#dto.id,authentication.principal.userId)")
    @Override
    public ResponseEntity<ApiResponse<?>> testing(String userId, TaskDto dto) {
        return ApiResponse.generateSuccessRes("Successfully Testing");
    }
}
