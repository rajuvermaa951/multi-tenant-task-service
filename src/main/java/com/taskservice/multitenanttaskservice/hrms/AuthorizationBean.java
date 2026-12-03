package com.taskservice.multitenanttaskservice.hrms;

import org.springframework.stereotype.Service;

@Service("taskAuthorization")
public class AuthorizationBean {
    
    public boolean canUpdateTask(Long id,String userId)
    {
        return true;
    }
}
