package com.music.resourceservice.dto;

public record ErrorResponse(
        String errorMessage,
        String errorCode
) {
}
