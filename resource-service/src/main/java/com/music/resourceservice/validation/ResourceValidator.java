package com.music.resourceservice.validation;

import com.music.resourceservice.exception.InvalidResourceException;
import org.springframework.stereotype.Component;

@Component
public class ResourceValidator {

    private static final String MP3_CONTENT_TYPE = "audio/mpeg";

    public void validateContentType(String contentType) {
        if (!MP3_CONTENT_TYPE.equalsIgnoreCase(contentType)) {
            throw new InvalidResourceException(
                    "Invalid file format: " + contentType
                        + ". Only MP3 files are allowed"
            );
        }
    }
}
