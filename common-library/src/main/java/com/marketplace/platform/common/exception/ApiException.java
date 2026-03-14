package com.marketplace.platform.common.exception;

import lombok.Getter;

import java.util.List;

@Getter
public class ApiException extends RuntimeException {

    private final int status;
    private final String error;
    private final List<String> details;

    public ApiException(int status, String message) {
        super(message);
        this.status = status;
        this.error = resolveError(status);
        this.details = null;
    }

    public ApiException(int status, String message, List<String> details) {
        super(message);
        this.status = status;
        this.error = resolveError(status);
        this.details = details;
    }

    private static String resolveError(int status) {
        return switch (status) {
            case 400 -> "Bad Request";
            case 401 -> "Unauthorized";
            case 403 -> "Forbidden";
            case 404 -> "Not Found";
            case 409 -> "Conflict";
            case 422 -> "Unprocessable Entity";
            default -> "Error";
        };
    }
}
