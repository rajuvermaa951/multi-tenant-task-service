package com.taskservice.multitenanttaskservice.exception;

public class TenantNotFoundException extends RuntimeException{
    public TenantNotFoundException(String message)
    {
        super(message);
    }
}
