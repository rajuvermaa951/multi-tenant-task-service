package com.taskservice.multitenanttaskservice.service;

import com.taskservice.multitenanttaskservice.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CommonServiceImpl implements CommonService{

    private final TaskRepository taskRepository;

    public CommonServiceImpl(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public boolean isManagerOrTL(String loggedUserId, String loggedUserType) {
        return loggedUserId != null && !loggedUserId.isBlank() && ( "TL".equals(loggedUserType) || "MN".equals(loggedUserType));
    }

    }

