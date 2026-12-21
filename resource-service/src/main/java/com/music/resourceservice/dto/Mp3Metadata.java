package com.music.resourceservice.dto;

public record Mp3Metadata(
        String name,
        String artist,
        String album,
        String duration,
        String year
) {
}
