package com.taskservice.multitenanttaskservice.exception;

import com.taskservice.multitenanttaskservice.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Arrays;
import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(InvalidRefreshTokenException.class)
    public ResponseEntity<ApiResponse<?>> handleInvalidRefreshTokenException(InvalidRefreshTokenException ex) {
        ApiResponse<?> apiResponse = new ApiResponse<>(
                false,
                ex.getMessage(),
                null
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.UNAUTHORIZED);
    }
    @ExceptionHandler(RoleNotFoundException.class)
    public ResponseEntity<ApiResponse<?>> roleNotFoundException(RoleNotFoundException ex){
        ApiResponse<?> apiResponse = new ApiResponse<>(
                false,
                ex.getMessage(),
                null
        );
        
        return new ResponseEntity<>(apiResponse, HttpStatus.NOT_FOUND);
    }
    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ApiResponse<?>> handleUserAlreadyExistsException(UserAlreadyExistsException e)
    {
        ApiResponse<?> apiResponse = new ApiResponse<>(
                false,
                e.getMessage(),
                null
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.CONFLICT);
    }
    
    @ExceptionHandler(AuthorizationDeniedException.class)
    public ResponseEntity<ApiResponse<?>> handleAuthorizationException(AuthorizationDeniedException e)
    {
        ApiResponse<?> apiResponse = new ApiResponse<>(
                false,
                "You are not authorized to perform this operation",
                null
        );
        return new ResponseEntity<>(apiResponse, HttpStatusCode.valueOf(403));
    }

    @ExceptionHandler(TenantNotFoundException.class)
    public ResponseEntity<ApiResponse<?>> handleTenantNotFoundException(TenantNotFoundException e)
    {
        ApiResponse<?> apiResponse = new ApiResponse<>(
                false,
                e.getMessage(),
                null
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.NOT_FOUND);
    }
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<?>> handleEmployeeNotFoundException(ResourceNotFoundException e)
    {
        
        ApiResponse<?> response = new ApiResponse<>(
                false,
                e.getMessage(),
                null
        );

        return  new ResponseEntity<>(response,HttpStatus.NOT_FOUND);
    }
    
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<?>> handleBadCredentialsException(BadCredentialsException e)
    {
        ApiResponse<?> response = new ApiResponse<>(
                false,
                "invalid credentials",
                null
        );
        return  new ResponseEntity<>(response,HttpStatus.UNAUTHORIZED);
    }
    
    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ApiResponse<?>> handleUsernameNotFoundException(UsernameNotFoundException e)
    {
      
        ApiResponse<?> response = new ApiResponse<>(
                false,
                "username not found",
                null
        );
        return  new ResponseEntity<>(response,HttpStatus.NOT_FOUND);
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<?>> handleValidationException(
            MethodArgumentNotValidException ex) {
        
        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .toList();
        
       
        String errorMessage = errors.get(0);
        return ApiResponse.generateFailedRes(errorMessage);
    }
    
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<?>> handleHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException ex) {
        assert ex.getSupportedMethods() != null;
        ApiResponse<?> response = new ApiResponse<>(
              false,
              "HTTP_METHOD_NOT_ALLOWED , USE : "+ Arrays.stream(ex.getSupportedMethods()).toList().get(0),
              null
      );
        return new ResponseEntity<>(response,HttpStatus.METHOD_NOT_ALLOWED);
    }
   
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<?>>  handleNoResourceFoundException(NoResourceFoundException e)
    {
        ApiResponse<?> response = new ApiResponse<>(
                false,
                "NOT_FOUND",
                null
        );
        return  new ResponseEntity<>(response,HttpStatus.NOT_FOUND);
    }
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponse<?>> runTimeException(RuntimeException e)
    {
        log.error("e: ", e);
        ApiResponse<?> response = new ApiResponse<>(
                false,
                "something went wrong",
                null
        );
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<?>> handleException(Exception e)
    {
        log.error("e: ", e);
        ApiResponse<?> response = new ApiResponse<>(
                false,
                "something went wrong",
                null
        );
        return new ResponseEntity<>(response,HttpStatus.INTERNAL_SERVER_ERROR);
    }


}
