package com.taskservice.multitenanttaskservice.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public  class  ApiResponse<T> {

    private boolean success;

    private String message;

    private Object data;

    public static ResponseEntity<ApiResponse<?>> generateSuccessRes(Object data)
    {
        ApiResponse<?> response = new ApiResponse<>(true,
                                                    "success",
                data == null? AppConstant.EMPTY_LIST:data);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    public static ResponseEntity<ApiResponse<?>> generateFailedRes(String message)
    {
        ApiResponse<?> response = new ApiResponse<>(
                false,
                message,
                AppConstant.EMPTY_LIST
        );
        return new ResponseEntity<>(response,HttpStatus.BAD_REQUEST);
    }
}