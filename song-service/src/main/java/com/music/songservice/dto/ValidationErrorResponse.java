package com.music.songservice.dto;

import java.util.Map;

public record ValidationErrorResponse(
        String errorMessage,
        String errorCode,
        Map<String, String> details
) {
    public ValidationErrorResponse{
        details = Map.copyOf(details);
    }
}
