package com.music.resourceservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "clients.song-service")
public record SongServiceProperties(
        String baseUrl
) {
}
