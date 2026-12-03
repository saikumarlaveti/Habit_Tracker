package com.habitflow.Exception;


public record ApiErrorResponse(
        String message,
        int status
) {
}
