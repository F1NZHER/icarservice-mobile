package com.example.icarservice.Models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ApiResponse<T> {
    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private T data;

    @SerializedName("errors")
    private List<ApiError> errors;

    public static class ApiError {
        @SerializedName("msg")
        private String message;

        @SerializedName("param")
        private String param;

        public String getMessage() { return message; }
        public String getParam() { return param; }
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public T getData() { return data; }
    public List<ApiError> getErrors() { return errors; }
}