package com.music.resourceservice.exception;

import lombok.Getter;

@Getter
public class SongServiceException extends RuntimeException {

    private final Integer upstreamStatus;

    public SongServiceException(String message) {
        this(message, null, null);
    }

    public SongServiceException(
            String message,
            Integer upstreamStatus,
            Throwable cause) {
        super(message, cause);
        this.upstreamStatus = upstreamStatus;
    }

}
