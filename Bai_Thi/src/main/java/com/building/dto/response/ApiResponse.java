package com.building.dto.response;

import org.springframework.http.HttpStatus;

public class ApiResponse<T> {

    private boolean success;
    private String message;
    private T data;
    private Object errors;
    private int httpStatus;

    public ApiResponse() {
    }

    public ApiResponse(boolean success, String message, T data, Object errors, int httpStatus) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.errors = errors;
        this.httpStatus = httpStatus;
    }

    public static <T> ApiResponse<T> success(String message, T data, HttpStatus status) {
        return new ApiResponse<>(true, message, data, null, status.value());
    }

    public static <T> ApiResponse<T> error(String message, Object errors, HttpStatus status) {
        return new ApiResponse<>(false, message, null, errors, status.value());
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public Object getErrors() {
        return errors;
    }

    public void setErrors(Object errors) {
        this.errors = errors;
    }

    public int getHttpStatus() {
        return httpStatus;
    }

    public void setHttpStatus(int httpStatus) {
        this.httpStatus = httpStatus;
    }
}
