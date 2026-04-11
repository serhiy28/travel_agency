package com.epam.finaltask.dto;

public class ApiResponse<T> {

    private final String statusCode;
    private final String statusMessage;
    private final T results;

    public ApiResponse(String statusCode, String statusMessage, T results) {
        this.statusCode = statusCode;
        this.statusMessage = statusMessage;
        this.results = results;
    }

    public static <T> ApiResponse<T> success(String statusMessage, T results) {
        return new ApiResponse<>("OK", statusMessage, results);
    }

    public static ApiResponse<Void> success(String statusMessage) {
        return new ApiResponse<>("OK", statusMessage, null);
    }

    public String getStatusCode() {
        return statusCode;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public T getResults() {
        return results;
    }
}
