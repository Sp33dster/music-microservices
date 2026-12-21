package com.music.resourceservice.client.dto;

public record SongRequest(
        Long id,
        String name,
        String artist,
        String album,
        String duration,
        String year
) {
}
