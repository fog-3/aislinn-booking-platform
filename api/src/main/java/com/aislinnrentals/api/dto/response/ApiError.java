package com.aislinnrentals.api.dto.response;

public class ApiError {
    private String timestamp;
    private String path;
    private int status;
    private String error;
    private String message;
    private String code;

    public ApiError() {}

    public ApiError(String timestamp, String path, int status, String error, String message, String code) {
        this.timestamp = timestamp;
        this.path = path;
        this.status = status;
        this.error = error;
        this.message = message;
        this.code = code;
    }

    public String getTimestamp() { return timestamp; }
    public String getPath() { return path; }
    public int getStatus() { return status; }
    public String getError() { return error; }
    public String getMessage() { return message; }
    public String getCode() { return code; }

    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    public void setPath(String path) { this.path = path; }
    public void setStatus(int status) { this.status = status; }
    public void setError(String error) { this.error = error; }
    public void setMessage(String message) { this.message = message; }
    public void setCode(String code) { this.code = code; }
}
