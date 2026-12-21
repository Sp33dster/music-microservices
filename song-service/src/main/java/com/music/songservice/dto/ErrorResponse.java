package com.music.songservice.dto;

public record ErrorResponse(
        String errorMessage,
        String errorCode
) {
}
